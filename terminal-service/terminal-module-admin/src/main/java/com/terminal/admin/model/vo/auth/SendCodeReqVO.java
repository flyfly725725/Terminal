package com.terminal.admin.model.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * 发送邮箱验证码请求。
 *
 * @author smile
 * @create 26-7-7 21:46
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SendCodeReqVO {

    @NotBlank(message = "邮箱不能为空")
    private String email;
}
