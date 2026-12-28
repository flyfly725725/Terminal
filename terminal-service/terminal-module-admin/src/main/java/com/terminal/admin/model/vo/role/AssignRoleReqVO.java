package com.terminal.admin.model.vo.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 分配角色请求
 */
@Data
@Schema(description = "分配角色请求")
public class AssignRoleReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @Schema(description = "用户UUID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String userUuid;

    @NotEmpty(message = "角色标识不能为空")
    @Schema(description = "角色标识列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> roleKeys;
}
