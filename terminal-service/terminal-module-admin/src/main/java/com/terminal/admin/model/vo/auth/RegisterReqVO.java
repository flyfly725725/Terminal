package com.terminal.admin.model.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * 用户注册请求。
 *
 * @author smile
 * @create 26-7-7 21:42
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterReqVO {

    @NotBlank(message = "邮箱不能为空")
    private String email;

    @NotBlank(message = "验证码不能为空")
    private String code;

    @NotBlank(message = "密码不能为空")
    private String password;

}
