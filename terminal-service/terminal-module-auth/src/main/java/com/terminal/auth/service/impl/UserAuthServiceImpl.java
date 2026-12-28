package com.terminal.auth.service.impl;

import com.terminal.auth.service.UserAuthService;
import com.terminal.common.domain.entity.SysUserAuthDO;
import com.terminal.common.domain.mapper.SysUserAuthMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * @author smile
 * @create 26-6-30 22:33
 */

@Service
public class UserAuthServiceImpl implements UserAuthService {

    @Resource
    private SysUserAuthMapper sysUserAuthMapper;

    /**
     * 按邮箱读取用户认证记录，供邮箱登录和注册校验使用。
     *
     * @param email 邮箱
     * @return 用户认证信息
     */
    @Override
    public SysUserAuthDO findByEmail(String email) {
        return sysUserAuthMapper.findByEmail(email);
    }

    /**
     * 按认证记录主键保存用户更新后的密码信息。
     *
     * @param auth 用户认证方式实体类
     */
    @Override
    public void updateBypassWord(SysUserAuthDO auth) {
        sysUserAuthMapper.updateById(auth);
    }

    /**
     * 保存用户认证记录，关联账号身份和登录凭据。
     *
     * @param auth 用户认证方式实体类
     */
    @Override
    public void insert(SysUserAuthDO auth) {
        sysUserAuthMapper.insert(auth);
    }
}
