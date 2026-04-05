package com.terminal.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 常用常量类
 */
@Getter
@AllArgsConstructor
public enum ConstantEnum {

    /**
     * 数据库是否删除
     */
    DATABASE_NOT_DELETE(0, "数据库未删除"),
    DATABASE_IS_DELETE(1, "数据库已删除"),

    ;
    // 常量
    private Integer code;
    // 描述
    private String msg;
}