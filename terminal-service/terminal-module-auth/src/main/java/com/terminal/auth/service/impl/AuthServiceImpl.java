package com.terminal.auth.service.impl;

import com.terminal.auth.handler.LoginHandler;
import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.model.dto.RegisterDTO;
import com.terminal.auth.model.dto.ResetPasswordDTO;
import com.terminal.auth.model.dto.SendCodeDTO;
import com.terminal.auth.model.dto.UpdatePasswordDTO;
import com.terminal.auth.model.vo.LoginUser;
import com.terminal.auth.service.AuthService;
import com.terminal.auth.service.TokenService;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.Result;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author smile
 * @create 26-6-30 22:21
 * @description 认证服务实现类
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Resource
    private List<LoginHandler> handlers;

    @Resource
    private TokenService tokenService;


    /**
     * 登录。
     *
     * @param request 用户登录请求
     * @return 登录认证令牌
     */
    @Override
    public String login(LoginRequest request) {

        // 校验登录方式
        LoginHandler handler = handlers.stream()
                .filter(i -> i.support() == request.getType())
                .findFirst()
                .orElseThrow(() -> new BizException(ResultCodeEnum.AUTH_TYPE_NOT_SUPPORT));

        LoginUser login = handler.login(request);

        // 生成token
        return tokenService.createToken(login, request);
    }

    /**
     * 登出。
     */
    @Override
    public void logout() {
        tokenService.logout();
    }

    /**
     * 修改密码。
     *
     * @param updatePasswordDTO 修改密码参数
     * @return 响应参数工具类
     */
    @Override
    public Result updatePassword(UpdatePasswordDTO updatePasswordDTO) {
        // 校验登录方式
        LoginHandler handler = handlers.stream()
                .filter(i -> i.support() == updatePasswordDTO.getType())
                .findFirst()
                .orElseThrow(() -> new BizException(ResultCodeEnum.AUTH_TYPE_NOT_SUPPORT));

        return handler.updatePassword(updatePasswordDTO);
    }

    /**
     * 注册。
     *
     * @param registerDto 用户注册参数
     * @return 响应参数工具类
     */
    @Override
    public Result register(RegisterDTO registerDto) {
        LoginHandler handler = handlers.stream()
                .filter(i -> i.support() == registerDto.getType())
                .findFirst()
                .orElseThrow(() -> new BizException(ResultCodeEnum.AUTH_TYPE_NOT_SUPPORT));

        return handler.register(registerDto);
    }

    /**
     * 发验证码。
     *
     * @param codeDTO 发送验证码参数
     * @return 响应参数工具类
     */
    @Override
    public Result sendCode(SendCodeDTO codeDTO) {
        LoginHandler handler = handlers.stream()
                .filter(i -> i.support() == codeDTO.getType())
                .findFirst()
                .orElseThrow(() -> new BizException(ResultCodeEnum.AUTH_TYPE_NOT_SUPPORT));

        return handler.sendCode(codeDTO.getEmail());
    }

    /**
     * 发送忘记密码重置验证码。
     *
     * @param codeDTO 发送验证码参数
     * @return 响应参数工具类
     */
    @Override
    public Result sendResetPasswordCode(SendCodeDTO codeDTO) {
        LoginHandler handler = handlers.stream()
                .filter(i -> i.support() == codeDTO.getType())
                .findFirst()
                .orElseThrow(() -> new BizException(ResultCodeEnum.AUTH_TYPE_NOT_SUPPORT));

        return handler.sendResetPasswordCode(codeDTO.getEmail());
    }

    /**
     * 通过验证码重置密码。
     *
     * @param resetPasswordDTO 忘记密码重置参数
     * @return 响应参数工具类
     */
    @Override
    public Result resetPassword(ResetPasswordDTO resetPasswordDTO) {
        LoginHandler handler = handlers.stream()
                .filter(i -> i.support() == resetPasswordDTO.getType())
                .findFirst()
                .orElseThrow(() -> new BizException(ResultCodeEnum.AUTH_TYPE_NOT_SUPPORT));

        return handler.resetPassword(resetPasswordDTO);
    }
}
