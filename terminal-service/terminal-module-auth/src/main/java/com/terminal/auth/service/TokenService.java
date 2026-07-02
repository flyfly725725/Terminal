package com.terminal.auth.service;

import com.terminal.auth.model.vo.LoginUser;

/**
 * @author smile
 * @create 26-7-1 9:48
 * @description token服务
 */
public interface TokenService {

    String createToken(LoginUser loginUser);

    void logout();
}
