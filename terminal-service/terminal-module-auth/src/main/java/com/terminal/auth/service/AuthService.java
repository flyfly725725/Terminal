package com.terminal.auth.service;

import com.terminal.auth.model.dto.RegisterDTO;
import com.terminal.auth.model.dto.ResetPasswordDTO;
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
     * 登录。
     *
     * @param request 用户登录请求
     * @return 登录认证令牌
     */
    String login(LoginRequest request);

    /**
     * 登出。
     */
    void logout();

    /**
     * 修改密码。
     *
     * @param updatePasswordDTO 修改密码参数
     * @return 响应参数工具类
     */
    Result updatePassword(UpdatePasswordDTO updatePasswordDTO);

    /**
     * 注册。
     *
     * @param registerDto 用户注册参数
     * @return 响应参数工具类
     */
    Result register(RegisterDTO registerDto);

    /**
     * 发验证码。
     *
     * @param codeDTO 发送验证码参数
     * @return 响应参数工具类
     */
    Result sendCode(SendCodeDTO codeDTO);

    /**
     * 发送忘记密码重置验证码。
     *
     * @param codeDTO 发送验证码参数
     * @return 响应参数工具类
     */
    Result sendResetPasswordCode(SendCodeDTO codeDTO);

    /**
     * 通过验证码重置密码。
     *
     * @param resetPasswordDTO 忘记密码重置参数
     * @return 响应参数工具类
     */
    Result resetPassword(ResetPasswordDTO resetPasswordDTO);
}
