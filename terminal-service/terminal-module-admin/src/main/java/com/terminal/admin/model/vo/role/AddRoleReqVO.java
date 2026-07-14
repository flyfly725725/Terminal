package com.terminal.admin.model.vo.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 新增角色请求
 */
@Data
@ApiModel(value = "新增角色请求")
public class AddRoleReqVO {

    @NotBlank(message = "角色标识不能为空")
    @Size(min = 2, max = 20, message = "角色标识长度为2-20个字符")
    @ApiModelProperty(value = "角色标识", required = true)
    private String roleKey;

    @NotBlank(message = "角色名称不能为空")
    @Size(min = 2, max = 20, message = "角色名称长度为2-20个字符")
    @ApiModelProperty(value = "角色名称", required = true)
    private String roleName;

    @ApiModelProperty(value = "角色描述")
    private String description;

    @ApiModelProperty(value = "排序")
    private Integer sortOrder;
}
