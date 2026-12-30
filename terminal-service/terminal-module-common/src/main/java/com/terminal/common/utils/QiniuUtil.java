package com.terminal.common.utils;

import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import com.qiniu.util.StringMap;
import com.terminal.common.config.QiniuProperties;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 七牛云存储工具类
 */
@Slf4j
@Component
@EnableConfigurationProperties(QiniuProperties.class)
public class QiniuUtil {

    // 上传目录统一按北京时间划分。
    private static final ZoneId STORAGE_ZONE = ZoneId.of("Asia/Shanghai");
    // 存储桶中的年/月/日目录格式。
    private static final DateTimeFormatter DATE_DIRECTORY = DateTimeFormatter.ofPattern("uuuu/MM/dd", Locale.ROOT);
    // 单次上传凭证的有效期，单位为秒。
    private static final long TOKEN_VALID_SECONDS = 300;
    // 图片格式名与保存时使用的扩展名。
    private static final Map<String, String> IMAGE_EXTENSIONS = Map.of(
            "jpeg", "jpg", "png", "png", "gif", "gif", "bmp", "bmp"
    );

    // 七牛云存储配置
    private final QiniuProperties properties;
    // 多次上传共用的 SDK 客户端
    private final UploadManager uploadManager;
    // 用于签发上传凭证
    private final Auth auth;
    // 用于拼接文件访问地址的 HTTPS 域名
    private final URI baseUri;

    /**
     * 构造函数，初始化七牛云存储工具类。
     *
     * @param properties 七牛云存储配置
     */
    public QiniuUtil(QiniuProperties properties) {
        this.properties = properties;
        // 启用七牛时，先检查必填配置和上传大小限制。
        Assert.hasText(properties.getAk(), "启用七牛上传时必须设置 qiniu.ak");
        Assert.hasText(properties.getSk(), "启用七牛上传时必须设置 qiniu.sk");
        Assert.hasText(properties.getBucket(), "启用七牛上传时必须设置 qiniu.bucket");
        Assert.hasText(properties.getDomain(), "启用七牛上传时必须设置 qiniu.domain");
        Assert.isTrue(properties.getMaxFileSize().toBytes() > 0, "七牛文件大小限制必须大于零");
        Assert.isTrue(properties.getMaxImageSize().toBytes() > 0, "七牛图片大小限制必须大于零");

        // 对象 Key 直接拼到 HTTPS 域名根路径下。
        URI domain = URI.create(properties.getDomain().trim());
        boolean validDomain = "https".equalsIgnoreCase(domain.getScheme()) && domain.getHost() != null
                && domain.getRawUserInfo() == null && domain.getRawQuery() == null && domain.getRawFragment() == null
                && (domain.getRawPath().isEmpty() || "/".equals(domain.getRawPath()));
        Assert.isTrue(validDomain, "qiniu.domain 必须是七牛绑定的 HTTPS 域名");

        baseUri = domain.resolve("/");
        auth = Auth.create(properties.getAk(), properties.getSk());
        // 由 SDK 根据存储桶自动选择上传区域。
        uploadManager = new UploadManager(Configuration.create(Region.autoRegion()));
    }

    /**
     * 校验大小和扩展名后，将允许的业务文件上传到日期目录。
     *
     * @param file 待上传文件
     * @return 文件的 HTTPS 访问地址
     */
    public String uploadFile(MultipartFile file) {
        long maxFileBytes = properties.getMaxFileSize().toBytes();
        validateSize(file, maxFileBytes);

        // 按文件扩展名检查允许上传的类型。
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (extension == null || !extension.matches("[A-Za-z0-9]+")) {
            throw invalidFile("文件扩展名无效");
        }
        boolean allowed = properties.getAllowedFileExtensions().stream()
                .anyMatch(value -> extension.equalsIgnoreCase(value.trim()));
        if (!allowed) {
            throw invalidFile("不支持该文件类型");
        }
        return upload(file, extension.toLowerCase(Locale.ROOT), maxFileBytes);
    }

    /**
     * 识别图片格式后上传，并使用识别出的格式确定扩展名。
     *
     * @param file 待上传图片
     * @return 图片的 HTTPS 访问地址
     */
    public String uploadImage(MultipartFile file) {
        long maxImageBytes = properties.getMaxImageSize().toBytes();
        validateSize(file, maxImageBytes);
        return upload(file, readImageExtension(file), maxImageBytes);
    }

    /**
     * 拦截空文件和超过当前入口大小限制的文件。
     *
     * @param file     待上传文件
     * @param maxBytes 字节数上限
     */
    private void validateSize(MultipartFile file, long maxBytes) {
        if (file == null || file.isEmpty()) {
            throw invalidFile("请选择非空文件");
        }
        if (file.getSize() > maxBytes) {
            throw invalidFile("文件大小不能超过 " + maxBytes + " 字节");
        }
    }

    /**
     * 根据 ImageReader 的格式名判断图片类型并匹配扩展名。
     *
     * @param file 待检查图片
     * @return 与图片实际格式对应的扩展名
     */
    private String readImageExtension(MultipartFile file) {
        try (InputStream input = file.getInputStream();
             ImageInputStream image = new MemoryCacheImageInputStream(input)) {
            // 从文件头识别格式，只读取 ImageReader 的格式名。
            Iterator<ImageReader> readers = ImageIO.getImageReaders(image);
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                try {
                    String extension = IMAGE_EXTENSIONS.get(reader.getFormatName().toLowerCase(Locale.ROOT));
                    if (extension != null) {
                        return extension;
                    }
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException e) {
            throw invalidFile("无法读取图片格式");
        }
        throw invalidFile("只支持 JPEG、PNG、GIF 和 BMP 图片");
    }

    /**
     * 按日期生成对象 Key，为单次上传授权并在七牛确认成功后返回访问地址。
     *
     * @param file      待上传文件
     * @param extension 经校验的文件扩展名
     * @param maxBytes  本次上传允许的最大字节数
     * @return 文件的 HTTPS 访问地址
     */
    private String upload(MultipartFile file, String extension, long maxBytes) {
        // 按日期生成目录，随机文件名用于避免重名。
        String dateDirectory = LocalDate.now(STORAGE_ZONE).format(DATE_DIRECTORY);
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        String key = dateDirectory + "/" + fileName;
        MediaType mediaType = MediaTypeFactory.getMediaType(fileName).orElse(MediaType.APPLICATION_OCTET_STREAM);

        // 为当前对象签发凭证，限制大小并禁止覆盖同名对象。
        StringMap policy = new StringMap().put("insertOnly", 1).put("fsizeLimit", maxBytes);
        String token = auth.uploadToken(properties.getBucket(), key, TOKEN_VALID_SECONDS, policy);

        // 通过输入流上传，七牛确认成功后返回访问地址。
        try (InputStream input = file.getInputStream()) {
            Response response = uploadManager.put(input, file.getSize(), key, token, null, mediaType.toString(), true);
            if (!response.isOK()) {
                throw new QiniuException(response);
            }
            response.close();
            return baseUri.resolve(key).toString();
        } catch (IOException e) {
            Response response = e instanceof QiniuException qiniuException ? qiniuException.response : null;
            log.warn("七牛上传失败，objectKey={}，status={}，requestId={}，errorType={}", key,
                    response == null ? null : response.statusCode, response == null ? null : response.reqId,
                    e.getClass().getSimpleName());
            throw new BizException(ResultCodeEnum.UPLOAD_FILE_ERROR);
        }
    }

    /**
     * 为调用方返回可识别的参数错误及文件校验失败原因。
     *
     * @param message 具体校验失败原因
     * @return 文件参数异常
     */
    private BizException invalidFile(String message) {
        BizException exception = new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        exception.setErrorMessage(message);
        return exception;
    }
}
