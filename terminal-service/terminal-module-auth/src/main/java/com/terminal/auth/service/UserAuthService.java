package com.terminal.auth.service;

import com.terminal.common.domain.entity.SysUserAuthDO;

/**
 * @author smile
 * @create 26-6-30 22:33
 * @description 用户认证服务
 */
public interface UserAuthService {

    SysUserAuthDO findByEmail(String email);

    void updateBypassWord(SysUserAuthDO auth);

    void insert(SysUserAuthDO auth);
}
