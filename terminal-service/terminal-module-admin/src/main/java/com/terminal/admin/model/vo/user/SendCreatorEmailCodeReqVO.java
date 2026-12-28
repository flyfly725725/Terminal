package com.terminal.admin.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * 创作者发送邮箱换绑验证码请求
 */
@Data
@Schema(description = "创作者发送邮箱换绑验证码请求")
public class SendCreatorEmailCodeReqVO {

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Schema(description = "新邮箱", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;
}
