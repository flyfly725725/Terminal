package com.terminal.common.enums.feedback;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 反馈处理状态
 */
@Getter
@AllArgsConstructor
public enum FeedbackStatusEnum {

    /**
     * 待处理
     */
    PENDING(1, "待处理"),

    /**
     * 处理中
     */
    PROCESSING(2, "处理中"),

    /**
     * 已完成
     */
    COMPLETED(3, "已完成"),

    /**
     * 已关闭
     */
    CLOSED(4, "已关闭");

    private final Integer code;
    private final String name;

    /**
     * 判断状态编码是否有效。
     *
     * @param code 待校验状态编码
     * @return 状态编码是否有效
     */
    public static boolean isValid(Integer code) {
        for (FeedbackStatusEnum status : values()) {
            if (status.code.equals(code)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 根据状态编码查找状态枚举。
     *
     * @param code 状态编码
     * @return 状态枚举，找不到时返回 null
     */
    public static FeedbackStatusEnum getByCode(Integer code) {
        for (FeedbackStatusEnum status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
