package com.terminal.auth.handler;

import com.terminal.auth.model.dto.RegisterDTO;
import com.terminal.auth.model.dto.ResetPasswordDTO;
import com.terminal.auth.model.dto.UpdatePasswordDTO;
import com.terminal.auth.model.vo.LoginUser;
import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.common.enums.auth.AuthType;
import com.terminal.common.utils.Result;

/**
 * @author smile
 * @create 26-6-30 22:29
 */
public interface LoginHandler {

    /**
     * 声明当前登录处理器支持的认证方式。
     *
     * @return 处理器支持的认证方式
     */
    AuthType support();

    /**
     * 登录。
     *
     * @param loginInfo 用户登录请求
     * @return 登录用户信息
     */
    LoginUser login(LoginRequest loginInfo);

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
     * 向指定邮箱发送验证码，并在 Redis 中设置有效期以限制重复发送。
     *
     * @param email 邮箱
     * @return 响应参数工具类
     */
    Result sendCode(String email);

    /**
     * 校验邮箱用户并发送重置密码验证码，在 Redis 中设置五分钟有效期。
     *
     * @param email 邮箱
     * @return 响应参数工具类
     */
    Result sendResetPasswordCode(String email);

    /**
     * 校验重置密码验证码并更新用户登录密码。
     *
     * @param resetPasswordDTO 忘记密码重置参数
     * @return 响应参数工具类
     */
    Result resetPassword(ResetPasswordDTO resetPasswordDTO);
}
