package com.terminal.admin.model.vo.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 更新角色请求
 */
@Data
@Schema(description = "更新角色请求")
public class UpdateRoleReqVO {

    @NotBlank(message = "角色ID不能为空")
    @Schema(description = "角色ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Size(min = 2, max = 20, message = "角色标识长度为2-20个字符")
    @Schema(description = "角色标识")
    private String roleKey;

    @Size(min = 2, max = 20, message = "角色名称长度为2-20个字符")
    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "角色描述")
    private String description;

    @Schema(description = "排序")
    private Integer sortOrder;
}
