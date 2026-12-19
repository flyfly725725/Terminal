package com.terminal.mp.service;

import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.auth.MpLoginRspVO;
import com.terminal.mp.model.vo.auth.MpUserInfoRspVO;

/**
 * 小程序认证 Service 接口
 */
public interface MpAuthService {

    /**
     * 小程序登录。
     *
     * @param request 小程序登录上下文
     * @return 登录响应
     */
    Result<MpLoginRspVO> login(LoginRequest request);

    /**
     * 获取当前登录用户信息。
     *
     * @return 用户信息
     */
    Result<MpUserInfoRspVO> getUserInfo();
}
