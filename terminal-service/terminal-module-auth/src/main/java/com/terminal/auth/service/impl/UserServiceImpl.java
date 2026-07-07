package com.terminal.auth.service.impl;

import com.terminal.auth.service.UserService;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * @author smile
 * @create 26-7-1 9:44
 */

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private SysUserMapper sysUserMapper;


    @Override
    public SysUserDO getByUuid(String uuid) {
        return sysUserMapper.selectById(uuid);
    }

    @Override
    public void updateLoginIp(String uuid, String ipAddress) {
        SysUserDO sysUserDO = sysUserMapper.selectById(uuid);

        sysUserDO.setLoginIp(ipAddress);
        sysUserDO.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(sysUserDO);
    }

    @Override
    public void insert(SysUserDO user) {
        sysUserMapper.insert(user);
    }
}
