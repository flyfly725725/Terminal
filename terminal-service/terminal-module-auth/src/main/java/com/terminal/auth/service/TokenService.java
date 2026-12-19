package com.terminal.auth.service;

import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.model.vo.LoginUser;

/**
 * @author smile
 * @create 26-7-1 9:48
 * @description token服务
 */
public interface TokenService {

    String CLIENT_TYPE = "clientType";
    String LOGIN_IP = "loginIp";
    String BROWSER = "browser";
    String OS = "os";
    String LOGIN_TIME = "loginTime";

    /**
     * 为已认证的用户创建登录会话并返回认证令牌。
     *
     * @param loginUser 登录用户信息
     * @return 登录认证令牌
     */
    String createToken(LoginUser loginUser);

    /**
     * 为设备签发登录令牌，同时记录登录端、设备及请求来源。
     */
    String createToken(LoginUser loginUser, LoginRequest request);

    /**
     * 退出当前用户的登录会话，使当前令牌失效。
     */
    void logout();
}
