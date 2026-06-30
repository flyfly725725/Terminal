package com.terminal.common.enums.article;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ClassName: ArticleTypeEnum
 * Package: com.terminal.common.enums
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-16 13:48
 * @Version 1.0
 */
@Getter
@AllArgsConstructor
public enum ArticleTypeEnum {

    NORMAL(1, "普通文章"),
    WIKI(2, "收录于知识库");

    private Integer value;
    private String description;

}
