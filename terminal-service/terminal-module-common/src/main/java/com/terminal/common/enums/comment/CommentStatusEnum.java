package com.terminal.common.enums.comment;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 评论状态
 */
@Getter
@AllArgsConstructor
public enum CommentStatusEnum {

    NORMAL(0, "正常"),
    HIDDEN(1, "已隐藏"),
    PENDING(2, "待审核");

    private final Integer code;
    private final String description;

    /**
     * 判断评论状态是否属于后台允许设置的显示或隐藏状态。
     *
     * @param code 编码
     * @return 是否属于允许设置的评论状态
     */
    public static boolean isManageable(Integer code) {
        return NORMAL.code.equals(code) || HIDDEN.code.equals(code);
    }
}
