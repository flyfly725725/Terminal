package com.terminal.common.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * ClassName: DeepSeekProperties
 * Package: com.terminal.common.config
 * Description:
 * deepseek配置
 * @Author: Smile
 * @Create: 26-1-17 23:32
 * @Version 1.0
 */

@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class DeepSeekProperties {

    @Value("${ai.url}")
    private String apiUrl;

    @Value("${ai.apiKey}")
    private String apiKey;
}
