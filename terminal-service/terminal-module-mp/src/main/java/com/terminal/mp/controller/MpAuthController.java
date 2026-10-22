package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.auth.MpLoginReqVO;
import com.terminal.mp.model.vo.auth.MpLoginRspVO;
import com.terminal.mp.model.vo.auth.MpUserInfoRspVO;
import com.terminal.mp.service.MpAuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 小程序认证 Controller
 */
@RestController
@RequestMapping("/mp")
@Api(tags = "小程序-认证接口")
@Slf4j
public class MpAuthController {

    @Resource
    private MpAuthService mpAuthService;

    /**
     * 小程序登录。
     *
     * @param reqVO 小程序登录请求 VO
     * @return 小程序登录响应 VO
     */
    @PostMapping("/auth/login")
    @ApiOperation("小程序登录")
    public Result<MpLoginRspVO> login(@RequestBody @Validated MpLoginReqVO reqVO) {
        return mpAuthService.login(reqVO);
    }

    /**
     * 获取当前用户信息。
     *
     * @return 小程序用户信息响应 VO
     */
    @PostMapping("/auth/userInfo")
    @ApiOperation("获取用户信息")
    public Result<MpUserInfoRspVO> getUserInfo() {
        return mpAuthService.getUserInfo();
    }
}
