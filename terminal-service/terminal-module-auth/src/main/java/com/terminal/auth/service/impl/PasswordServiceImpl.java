package com.terminal.auth.service.impl;

import com.terminal.auth.service.PasswordService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * @author smile
 * @create 26-7-1 9:23
 */

@Service
public class PasswordServiceImpl implements PasswordService {

    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 比对用户输入的原始密码与已保存的加密密码。
     *
     * @param credential 原始密码
     * @param encodedPassword 加密密码
     * @return 原始密码是否与已保存的加密密码匹配
     */
    @Override
    public boolean matches(String credential, String encodedPassword) {
        return passwordEncoder.matches(credential, encodedPassword);
    }
}
