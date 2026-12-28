package com.terminal.admin.model.vo.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 新增角色请求
 */
@Data
@Schema(description = "新增角色请求")
public class AddRoleReqVO {

    @NotBlank(message = "角色标识不能为空")
    @Size(min = 2, max = 20, message = "角色标识长度为2-20个字符")
    @Schema(description = "角色标识", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleKey;

    @NotBlank(message = "角色名称不能为空")
    @Size(min = 2, max = 20, message = "角色名称长度为2-20个字符")
    @Schema(description = "角色名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleName;

    @Schema(description = "角色描述")
    private String description;

    @Schema(description = "排序")
    private Integer sortOrder;
}
