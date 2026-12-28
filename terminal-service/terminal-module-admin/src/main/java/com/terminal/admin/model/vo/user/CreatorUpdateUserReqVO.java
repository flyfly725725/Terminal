package com.terminal.admin.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 创作者修改用户信息请求
 */
@Data
@Schema(description = "创作者修改用户信息请求")
public class CreatorUpdateUserReqVO {

    @Size(min = 2, max = 20, message = "昵称长度为2-20个字符")
    @Schema(description = "用户昵称")
    private String nickName;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Size(min = 6, max = 6, message = "验证码长度为6个字符")
    @Pattern(regexp = "\\d{6}", message = "验证码格式不正确")
    @Schema(description = "新邮箱验证码")
    private String emailCode;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "职业")
    private String occupation;
}
