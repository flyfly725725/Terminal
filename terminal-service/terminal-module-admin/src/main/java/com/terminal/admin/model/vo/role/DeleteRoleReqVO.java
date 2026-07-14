package com.terminal.admin.model.vo.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 删除角色请求
 */
@Data
@ApiModel(value = "删除角色请求")
public class DeleteRoleReqVO {

    @NotBlank(message = "角色ID不能为空")
    @ApiModelProperty(value = "角色ID", required = true)
    private String id;
}
