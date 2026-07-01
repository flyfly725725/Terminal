package com.terminal.auth.service.impl;

import com.terminal.auth.service.PasswordService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author smile
 * @create 26-7-1 9:23
 */

@Service
public class PasswordServiceImpl implements PasswordService {

    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    public boolean matches(String credential, String encodedPassword) {
        return passwordEncoder.matches(credential, encodedPassword);
    }
}
