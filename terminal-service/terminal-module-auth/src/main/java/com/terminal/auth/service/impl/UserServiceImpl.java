package com.terminal.auth.service.impl;

import com.terminal.auth.service.UserService;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

/**
 * @author smile
 * @create 26-7-1 9:44
 */

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private SysUserMapper sysUserMapper;


    /**
     * 按用户UUID读取用户资料，供登录会话和身份校验使用。
     *
     * @param uuid 用户UUID
     * @return 用户基础资料
     */
    @Override
    public SysUserDO getByUuid(String uuid) {
        return sysUserMapper.selectById(uuid);
    }

    /**
     * 保存用户最近一次登录所使用的IP地址。
     *
     * @param uuid 用户UUID
     * @param ipAddress IP地址
     */
    @Override
    public void updateLoginIp(String uuid, String ipAddress) {
        SysUserDO sysUserDO = sysUserMapper.selectById(uuid);

        sysUserDO.setLoginIp(ipAddress);
        sysUserDO.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(sysUserDO);
    }

    /**
     * 保存新用户的基础资料。
     *
     * @param user 用户信息实体类
     */
    @Override
    public void insert(SysUserDO user) {
        sysUserMapper.insert(user);
    }
}
