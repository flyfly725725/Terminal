package com.terminal.jwt.service;

import com.terminal.common.domain.entity.UserDO;
import com.terminal.common.domain.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserDetailServiceImpl {

    @Autowired
    private UserMapper userMapper;

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    public UserDO findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
}
