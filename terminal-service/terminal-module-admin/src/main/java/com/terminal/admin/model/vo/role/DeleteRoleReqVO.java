package com.terminal.admin.model.vo.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 删除角色请求
 */
@Data
@Schema(description = "删除角色请求")
public class DeleteRoleReqVO {

    @NotBlank(message = "角色ID不能为空")
    @Schema(description = "角色ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;
}
