package com.terminal.admin.model.vo.session;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;

/**
 * 管理员下线指定账号的单个会话。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class KickoutSessionReqVO extends KickoutMySessionReqVO {

    @NotBlank(message = "用户 UUID 不能为空")
    private String userUuid;
}
