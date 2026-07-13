package com.terminal.mp.service.impl;

import com.terminal.common.domain.mapper.SysUserAuthMapper;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.auth.MpLoginReqVO;
import com.terminal.mp.model.vo.auth.MpLoginRspVO;
import com.terminal.mp.model.vo.auth.MpUserInfoRspVO;
import com.terminal.mp.service.MpAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 小程序认证 Service 实现类
 */
@Slf4j
@Service
public class MpAuthServiceImpl implements MpAuthService {

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private SysUserAuthMapper sysUserAuthMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    public Result<MpUserInfoRspVO> getUserInfo() {
        return null;
    }

    @Override
    public Result<MpLoginRspVO> login(MpLoginReqVO reqVO) {
        return null;

    }
}
