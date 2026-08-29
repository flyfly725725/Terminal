package com.terminal.admin.model.vo.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

/**
 * 创作者发送邮箱换绑验证码请求
 */
@Data
@ApiModel(value = "创作者发送邮箱换绑验证码请求")
public class SendCreatorEmailCodeReqVO {

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @ApiModelProperty(value = "新邮箱", required = true)
    private String email;
}
