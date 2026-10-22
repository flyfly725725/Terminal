package com.terminal.auth.service;

import com.terminal.common.domain.entity.SysUserAuthDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.SysUserAuthMapper;
import com.terminal.common.domain.mapper.SysUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserDetailServiceImpl {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysUserAuthMapper sysUserAuthMapper;

    /**
     * 根据用户名查询用户（通过认证表关联）。
     *
     * @param username 用户名
     * @return 用户信息
     */
    public SysUserDO findByUsername(String username) {
        // 先查询认证记录
        SysUserAuthDO auth = sysUserAuthMapper.findByUsername(username);
        if (auth == null) {
            return null;
        }
        // 再查询用户信息
        return sysUserMapper.selectById(auth.getUserUuid());
    }
}
