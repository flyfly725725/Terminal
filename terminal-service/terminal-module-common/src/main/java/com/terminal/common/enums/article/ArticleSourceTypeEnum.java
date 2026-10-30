package com.terminal.common.enums.article;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文章来源类型，与知识库收录类型独立。
 */
@Getter
@AllArgsConstructor
public enum ArticleSourceTypeEnum {

    ORIGINAL(1, "原创"),
    REPRINT(2, "转载");

    private final Integer value;
    private final String description;
}
