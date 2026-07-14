package com.terminal.admin.model.vo.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 更新角色请求
 */
@Data
@ApiModel(value = "更新角色请求")
public class UpdateRoleReqVO {

    @NotBlank(message = "角色ID不能为空")
    @ApiModelProperty(value = "角色ID", required = true)
    private String id;

    @Size(min = 2, max = 20, message = "角色标识长度为2-20个字符")
    @ApiModelProperty(value = "角色标识")
    private String roleKey;

    @Size(min = 2, max = 20, message = "角色名称长度为2-20个字符")
    @ApiModelProperty(value = "角色名称")
    private String roleName;

    @ApiModelProperty(value = "角色描述")
    private String description;

    @ApiModelProperty(value = "排序")
    private Integer sortOrder;
}
