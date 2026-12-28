package com.terminal.admin.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * 管理员重置用户密码请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理员重置用户密码请求")
public class ResetUserPasswordReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @Schema(description = "用户UUID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String uuid;
}
