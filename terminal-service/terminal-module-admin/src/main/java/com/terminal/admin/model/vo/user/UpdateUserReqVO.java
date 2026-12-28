package com.terminal.admin.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 更新用户请求
 */
@Data
@Schema(description = "更新用户请求")
public class UpdateUserReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @Schema(description = "用户UUID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String uuid;

    @Size(min = 2, max = 20, message = "用户名长度为2-20个字符")
    @Schema(description = "用户名")
    private String username;

    @Schema(description = "用户昵称")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "职业")
    private String occupation;

    @Schema(description = "位置")
    private String location;
}
