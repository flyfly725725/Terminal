package com.terminal.admin.model.vo.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 删除用户请求
 */
@Data
@ApiModel(value = "删除用户请求")
public class DeleteUserReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @ApiModelProperty(value = "用户UUID", required = true)
    private String uuid;
}
