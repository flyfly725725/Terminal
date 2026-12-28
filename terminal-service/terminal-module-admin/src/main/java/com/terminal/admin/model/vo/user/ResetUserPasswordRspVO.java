package com.terminal.admin.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员重置用户密码响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理员重置用户密码响应")
public class ResetUserPasswordRspVO {

    @Schema(description = "用户UUID")
    private String uuid;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "重置后的临时密码")
    private String temporaryPassword;
}
