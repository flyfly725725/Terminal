package com.terminal.admin.model.vo.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 移除角色请求
 */
@Data
@Schema(description = "移除角色请求")
public class RemoveRoleReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @Schema(description = "用户UUID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String userUuid;

    @NotBlank(message = "角色标识不能为空")
    @Schema(description = "角色标识", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleKey;
}
