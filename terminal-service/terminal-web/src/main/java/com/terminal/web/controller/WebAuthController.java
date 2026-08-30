package com.terminal.web.controller;

import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.model.dto.RegisterDTO;
import com.terminal.auth.model.dto.SendCodeDTO;
import com.terminal.auth.service.AuthService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.enums.auth.AuthType;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.auth.WebLoginReqVO;
import com.terminal.web.model.vo.auth.WebLoginRspVO;
import com.terminal.web.model.vo.auth.WebRegisterReqVO;
import com.terminal.web.model.vo.auth.WebSendCodeReqVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 前台认证接口
 */
@RestController
@RequestMapping("/auth")
@Api(tags = "前台认证")
public class WebAuthController {

    @Resource
    private AuthService authService;

    @PostMapping("/login")
    @RateLimiter(key = "web:auth:login", time = 60, count = 10, failOpen = false)
    @ApiOperation(value = "前台登录")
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

    @PostMapping("/register")
    @RateLimiter(key = "web:auth:register", time = 600, count = 5, failOpen = false)
    @ApiOperation(value = "前台注册")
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

    @PostMapping("/code/send")
    @RateLimiter(key = "web:auth:code:send", time = 600, count = 5, failOpen = false)
    @ApiOperation(value = "发送前台注册验证码")
    @ApiOperationLog(description = "发送前台注册验证码")
    public Result sendCode(@RequestBody @Validated WebSendCodeReqVO reqVO) {
        SendCodeDTO sendCodeDTO = SendCodeDTO.builder()
                .type(AuthType.EMAIL)
                .email(reqVO.getEmail())
                .build();
        return authService.sendCode(sendCodeDTO);
    }

    @PostMapping("/logout")
    @ApiOperation(value = "前台退出登录")
    @ApiOperationLog(description = "前台退出登录")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }
}
