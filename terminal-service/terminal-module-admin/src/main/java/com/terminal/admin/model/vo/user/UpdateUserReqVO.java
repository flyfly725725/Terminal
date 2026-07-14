package com.terminal.admin.model.vo.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 更新用户请求
 */
@Data
@ApiModel(value = "更新用户请求")
public class UpdateUserReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @ApiModelProperty(value = "用户UUID", required = true)
    private String uuid;

    @Size(min = 2, max = 20, message = "用户名长度为2-20个字符")
    @ApiModelProperty(value = "用户名")
    private String username;

    @ApiModelProperty(value = "用户昵称")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "性别")
    private String gender;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "职业")
    private String occupation;

    @ApiModelProperty(value = "位置")
    private String location;
}
