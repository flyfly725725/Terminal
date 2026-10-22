package com.terminal.admin.utils;

import com.terminal.admin.config.MinioProperties;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * ClassName: MinioUtil
 * Package: com.terminal.weblog.admin.utils
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-10 10:39
 * @Version 1.0
 */

@Component
@Slf4j
public class MinioUtil {

    @Autowired
    private MinioProperties minioProperties;

    @Autowired
    private MinioClient minioClient;

    /**
     * 上传文件。
     *
     * @param file 上传文件
     * @return 上传文件的访问地址
     * @throws Exception
     */
    public String uploadFile(MultipartFile file) throws Exception {

        if (file == null || file.getSize() == 0) {
            log.error("==> 文件上传异常：文件大小不能为空");
            throw new RuntimeException("文件大小不能为空");
        }

        //文件原始名称
        String oldFileName = file.getOriginalFilename();
        //文件的ContentType
        String contentType = file.getContentType();

        //生成随机文件名，将UUID中的-替换成空
        String replace = UUID.randomUUID().toString().replace("-", "");

        //文件后缀
        String suffix = oldFileName.substring(oldFileName.lastIndexOf("."));
        //拼接文件名
        String objectName = String.format("%s%s", replace, suffix);

        log.info("==> 开始上传文件至minio,ObjectName:{}", objectName);

        //上传文件到minio
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(minioProperties.getBucketName())
                .object(objectName)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(contentType)
                .build());

        //文件访问地址
        String url = String.format("%s/%s/%s", minioProperties.getEndpoint(), minioProperties.getBucketName(), objectName);
        log.info("文件上传至minio成功，访问路径：{}", url);

        return url;

    }


}
