package com.terminal.admin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * ClassName: MinioProperties
 * Package: com.terminal.weblog.admin.config
 * Description:
 *  minio配置
 * @Author: Smile
 * @Create: 25-8-10 10:09
 * @Version 1.0
 */

@Data
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {

    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucketName;
}
