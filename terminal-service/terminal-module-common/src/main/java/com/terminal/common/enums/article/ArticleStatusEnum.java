package com.terminal.common.enums.article;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author smile
 * @create 26-6-30 11:03
 */
@Getter
@AllArgsConstructor
public enum ArticleStatusEnum {
    /**
     * 数据库是否删除
     */
    ARTICLE_STATUS_DRAFT(0, "草稿"),
    ARTICLE_STATUS_PUBLISHED(1, "已发布");


    // 常量
    private Integer code;
    // 描述
    private String msg;

}
