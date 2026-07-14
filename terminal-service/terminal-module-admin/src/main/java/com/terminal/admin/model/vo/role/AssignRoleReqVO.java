package com.terminal.admin.model.vo.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 分配角色请求
 */
@Data
@ApiModel(value = "分配角色请求")
public class AssignRoleReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @ApiModelProperty(value = "用户UUID", required = true)
    private String userUuid;

    @NotBlank(message = "角色标识不能为空")
    @ApiModelProperty(value = "角色标识", required = true)
    private String roleKey;
}
