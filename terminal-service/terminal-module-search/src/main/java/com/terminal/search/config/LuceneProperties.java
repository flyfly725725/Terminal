package com.terminal.search.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * ClassName: LuceneProperties
 * Package: com.terminal.search.config
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-15 21:22
 * @Version 1.0
 */

@ConfigurationProperties(prefix = "lucene")
@Component
@Data
public class LuceneProperties {

    /**
     * 索引存放的文件夹
     */
    private String indexDir;
}
