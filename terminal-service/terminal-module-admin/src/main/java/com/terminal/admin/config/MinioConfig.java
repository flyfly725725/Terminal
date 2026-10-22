package com.terminal.admin.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ClassName: MinioConfig
 * Package: com.terminal.weblog.admin.config
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-10 10:10
 * @Version 1.0
 */

@Configuration
public class MinioConfig {

    @Autowired
    private MinioProperties minioProperties;

    /**
     * 按对象存储配置创建客户端，供文件上传使用。
     *
     * @return 对象存储客户端
     */
    @Bean
    public MinioClient minioClient(){
        //构建minio客户端
        return MinioClient.builder()
                .endpoint(minioProperties.getEndpoint())
                .credentials(minioProperties.getAccessKey(), minioProperties.getSecretKey())
                .build();
    }
}
