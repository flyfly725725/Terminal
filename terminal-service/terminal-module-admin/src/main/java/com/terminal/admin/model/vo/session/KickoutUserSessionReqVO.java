package com.terminal.admin.model.vo.session;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 管理员批量下线目标账号的会话。
 */
@Data
public class KickoutUserSessionReqVO {

    @NotBlank(message = "用户 UUID 不能为空")
    private String userUuid;
}
