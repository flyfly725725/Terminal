package com.terminal.common.enums.link;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ClassName: LinkStatusEnum
 * Package: com.terminal.common.enums
 * Description:
 * 友链枚举
 */

@Getter
@AllArgsConstructor
public enum LinkStatusEnum {

    /**
     * 待审核
     */
    WAIT_AUDIT(0, "待审核"),
    /**
     * 审核通过
     */
    AUDIT_PASS(1, "审核通过"),
    /**
     * 审核拒绝
     */
    AUDIT_REJECT(2, "审核拒绝");

    private Integer status;
    private String msg;
}
