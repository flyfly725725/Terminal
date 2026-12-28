package com.terminal.mp.controller;

import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.enums.auth.AuthType;
import com.terminal.common.enums.auth.SessionClientTypeEnum;
import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.auth.MpLoginReqVO;
import com.terminal.mp.model.vo.auth.MpLoginRspVO;
import com.terminal.mp.model.vo.auth.MpUserInfoRspVO;
import com.terminal.mp.service.MpAuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 小程序认证 Controller
 */
@RestController
@RequestMapping("/mp")
@Tag(name = "小程序-认证接口")
@Slf4j
public class MpAuthController {

    @Resource
    private MpAuthService mpAuthService;

    /**
     * 小程序登录。
     *
     * @param reqVO 小程序登录请求 VO
     * @param request HTTP 请求
     * @return 小程序登录响应 VO
     */
    @PostMapping("/auth/login")
    @Operation(summary = "小程序登录")
    @RateLimiter(key = "mp:auth:login", time = 60, count = 10, failOpen = false)
    public Result<MpLoginRspVO> login(@RequestBody @Validated MpLoginReqVO reqVO, HttpServletRequest request) {
        LoginRequest loginRequest = LoginRequest.builder()
                .type(AuthType.EMAIL)
                .principal(reqVO.getUsername())
                .credential(reqVO.getPassword())
                .clientType(SessionClientTypeEnum.MP.name())
                .request(request)
                .build();
        return mpAuthService.login(loginRequest);
    }

    /**
     * 获取当前用户信息。
     *
     * @return 小程序用户信息响应 VO
     */
    @PostMapping("/auth/userInfo")
    @Operation(summary = "获取用户信息")
    public Result<MpUserInfoRspVO> getUserInfo() {
        return mpAuthService.getUserInfo();
    }
}
