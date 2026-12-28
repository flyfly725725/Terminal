package com.terminal.web.controller;

import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.model.dto.RegisterDTO;
import com.terminal.auth.model.dto.ResetPasswordDTO;
import com.terminal.auth.model.dto.SendCodeDTO;
import com.terminal.auth.service.AuthService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.enums.auth.AuthType;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.auth.WebLoginReqVO;
import com.terminal.web.model.vo.auth.WebLoginRspVO;
import com.terminal.web.model.vo.auth.WebRegisterReqVO;
import com.terminal.web.model.vo.auth.WebResetPasswordReqVO;
import com.terminal.web.model.vo.auth.WebSendCodeReqVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 前台认证接口
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "前台认证")
public class WebAuthController {

    @Resource
    private AuthService authService;

    /**
     * 前台登录。
     *
     * @param reqVO 前台登录请求
     * @param request HTTP请求
     * @return 前台登录响应
     */
    @PostMapping("/login")
    @RateLimiter(key = "web:auth:login", time = 60, count = 10, failOpen = false)
    @Operation(summary = "前台登录")
    @ApiOperationLog(description = "前台登录")
    public Result<WebLoginRspVO> login(@RequestBody @Validated WebLoginReqVO reqVO,
            HttpServletRequest request) {
        LoginRequest loginRequest = LoginRequest.builder()
                .type(AuthType.EMAIL)
                .principal(reqVO.getEmail())
                .credential(reqVO.getPassword())
                .request(request)
                .build();
        return Result.success(new WebLoginRspVO(authService.login(loginRequest)));
    }

    /**
     * 前台注册。
     *
     * @param reqVO 前台注册请求
     * @param request HTTP请求
     * @return 响应参数工具类
     */
    @PostMapping("/register")
    @RateLimiter(key = "web:auth:register", time = 600, count = 5, failOpen = false)
    @Operation(summary = "前台注册")
    @ApiOperationLog(description = "前台注册")
    public Result register(@RequestBody @Validated WebRegisterReqVO reqVO, HttpServletRequest request) {
        RegisterDTO registerDTO = RegisterDTO.builder()
                .type(AuthType.EMAIL)
                .email(reqVO.getEmail())
                .code(reqVO.getCode())
                .password(reqVO.getPassword())
                .request(request)
                .build();
        return authService.register(registerDTO);
    }

    /**
     * 发送前台注册验证码。
     *
     * @param reqVO 前台发送验证码请求
     * @return 响应参数工具类
     */
    @PostMapping("/code/send")
    @RateLimiter(key = "web:auth:code:send", time = 600, count = 5, failOpen = false)
    @Operation(summary = "发送前台注册验证码")
    @ApiOperationLog(description = "发送前台注册验证码")
    public Result sendCode(@RequestBody @Validated WebSendCodeReqVO reqVO) {
        SendCodeDTO sendCodeDTO = SendCodeDTO.builder()
                .type(AuthType.EMAIL)
                .email(reqVO.getEmail())
                .build();
        return authService.sendCode(sendCodeDTO);
    }

    /**
     * 发送前台重置密码验证码。
     *
     * @param reqVO 前台发送验证码请求
     * @return 响应参数工具类
     */
    @PostMapping("/password/code/send")
    @RateLimiter(key = "web:auth:password:code:send", time = 600, count = 5, failOpen = false)
    @Operation(summary = "发送前台重置密码验证码")
    @ApiOperationLog(description = "发送前台重置密码验证码")
    public Result sendResetPasswordCode(@RequestBody @Validated WebSendCodeReqVO reqVO) {
        SendCodeDTO sendCodeDTO = SendCodeDTO.builder()
                .type(AuthType.EMAIL)
                .email(reqVO.getEmail())
                .build();
        return authService.sendResetPasswordCode(sendCodeDTO);
    }

    /**
     * 前台通过验证码重置密码。
     *
     * @param reqVO 前台忘记密码重置请求
     * @return 响应参数工具类
     */
    @PostMapping("/password/reset")
    @RateLimiter(key = "web:auth:password:reset", time = 600, count = 5, failOpen = false)
    @Operation(summary = "前台重置密码")
    @ApiOperationLog(description = "前台重置密码")
    public Result resetPassword(@RequestBody @Validated WebResetPasswordReqVO reqVO) {
        ResetPasswordDTO resetPasswordDTO = ResetPasswordDTO.builder()
                .type(AuthType.EMAIL)
                .email(reqVO.getEmail())
                .code(reqVO.getCode())
                .password(reqVO.getPassword())
                .build();
        return authService.resetPassword(resetPasswordDTO);
    }

    /**
     * 前台退出登录。
     *
     * @return 退出登录结果
     */
    @PostMapping("/logout")
    @Operation(summary = "前台退出登录")
    @ApiOperationLog(description = "前台退出登录")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }
}
