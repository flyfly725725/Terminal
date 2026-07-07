package com.terminal.auth.service;

import com.terminal.auth.model.dto.RegisterDTO;
import com.terminal.auth.model.dto.SendCodeDTO;
import com.terminal.auth.model.dto.UpdatePasswordDTO;
import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.common.utils.Result;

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

    /**
     * 修改密码
     * @param updatePasswordDTO
     * @return
     */
    Result updatePassword(UpdatePasswordDTO updatePasswordDTO);

    /**
     *  注册
     * @param registerDto
     * @return R
     */
    Result register(RegisterDTO registerDto);

    /**
     *  发验证码
     * @param codeDTO
     * @return R
     */
    Result sendCode(SendCodeDTO codeDTO);
}
