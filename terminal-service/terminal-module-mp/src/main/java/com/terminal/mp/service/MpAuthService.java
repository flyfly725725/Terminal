package com.terminal.mp.service;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.auth.MpLoginReqVO;
import com.terminal.mp.model.vo.auth.MpLoginRspVO;
import com.terminal.mp.model.vo.auth.MpUserInfoRspVO;

/**
 * 小程序认证 Service 接口
 */
public interface MpAuthService {

    /**
     * 小程序登录。
     *
     * @param reqVO 小程序登录请求 VO
     * @return 登录响应（token + 用户信息）
     */
    Result<MpLoginRspVO> login(MpLoginReqVO reqVO);

    /**
     * 获取当前登录用户信息。
     *
     * @return 用户信息
     */
    Result<MpUserInfoRspVO> getUserInfo();
}
