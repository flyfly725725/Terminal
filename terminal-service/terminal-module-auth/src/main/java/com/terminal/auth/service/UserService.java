package com.terminal.auth.service;

import com.terminal.common.domain.entity.SysUserDO;

/**
 * @author smile
 * @create 26-7-1 9:43
 * @description 用户服务
 */
public interface UserService {

    SysUserDO getByUuid(String uuid);

    void updateLoginIp(String uuid, String ipAddress);

    void insert(SysUserDO user);
}
