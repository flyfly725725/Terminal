package com.terminal.mp.model.vo.auth;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 小程序登录请求 VO
 */
@Data
public class MpLoginReqVO {

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
}
