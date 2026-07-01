package com.terminal.auth.service;

import com.terminal.common.domain.dto.LoginRequest;

/**
 * @author smile
 * @create 26-6-30 22:20
 * @description 认证服务入口
 */
public interface AuthService {

    /**
     * 登录
     *
     * @param request 登录请求
     * @return token
     */
    String login(LoginRequest request);

    /**
     * 登出
     */
    void logout();

}
