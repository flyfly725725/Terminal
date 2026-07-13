package com.terminal.common.enums.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author smile
 * @create 26-7-13 15:03
 */

@Getter
@AllArgsConstructor
public enum StateEnum {


     NORMAL(0, "正常"),
    FREEZE(1, "冻结"),
    DELETED(2, "删除");


    // 常量
    private Integer code;
    // 描述
    private String msg;

}
