package com.terminal.mp.service.impl;

import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.service.AuthService;
import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.auth.MpLoginRspVO;
import com.terminal.mp.model.vo.auth.MpUserInfoRspVO;
import com.terminal.mp.service.MpAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * 小程序认证 Service 实现类
 */
@Slf4j
@Service
public class MpAuthServiceImpl implements MpAuthService {

    @Resource
    private AuthService authService;

    /**
     * 获取当前登录用户信息。
     *
     * @return 小程序用户信息响应 VO
     */
    @Override
    public Result<MpUserInfoRspVO> getUserInfo() {
        return null;
    }

    /**
     * 复用邮箱认证为小程序签发会话，同时沿用小程序的响应格式。
     *
     * @param request 小程序登录上下文
     * @return 小程序登录响应 VO
     */
    @Override
    public Result<MpLoginRspVO> login(LoginRequest request) {
        return Result.success(new MpLoginRspVO(authService.login(request)));
    }
}
