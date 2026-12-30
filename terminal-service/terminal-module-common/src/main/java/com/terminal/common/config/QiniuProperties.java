package com.terminal.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

import java.util.Set;

/**
 * 七牛云对象存储配置，由部署环境提供凭据和访问地址。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "qiniu")
public class QiniuProperties {

    // 七牛云访问密钥
    private String ak;
    // 七牛云密密钥
    private String sk;
    // 七牛云存储桶名称
    private String bucket;
    // 七牛云访问域名
    private String domain;
    // 七牛云最大文件大小
    private DataSize maxFileSize = DataSize.ofMegabytes(20);
    // 七牛云最大图片大小
    private DataSize maxImageSize = DataSize.ofMegabytes(10);
    // 七牛云允许的文件扩展名
    private Set<String> allowedFileExtensions = Set.of(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "pdf", "txt", "csv", "zip",
            "doc", "docx", "xls", "xlsx", "ppt", "pptx"
    );
}
