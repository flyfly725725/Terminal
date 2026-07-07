package com.terminal.auth.service.impl;

import com.terminal.auth.service.UserAuthService;
import com.terminal.common.domain.entity.SysUserAuthDO;
import com.terminal.common.domain.mapper.SysUserAuthMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author smile
 * @create 26-6-30 22:33
 */

@Service
public class UserAuthServiceImpl implements UserAuthService {

    @Resource
    private SysUserAuthMapper sysUserAuthMapper;

    /**
     * 根据邮箱查询用户认证信息
     *
     * @param email 邮箱
     * @return 用户认证信息
     */
    @Override
    public SysUserAuthDO findByEmail(String email) {
        return sysUserAuthMapper.findByEmail(email);
    }

    @Override
    public void updateBypassWord(SysUserAuthDO auth) {
        sysUserAuthMapper.updateById(auth);
    }

    @Override
    public void insert(SysUserAuthDO auth) {
        sysUserAuthMapper.insert(auth);
    }
}
