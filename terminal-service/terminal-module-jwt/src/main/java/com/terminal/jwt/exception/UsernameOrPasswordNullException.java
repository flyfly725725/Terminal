package com.terminal.jwt.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * @author: Lf
 * @date: 2023-08-24 17:11
 * @description: 用户名或者密码为空异�?
 **/
public class UsernameOrPasswordNullException extends AuthenticationException {
    public UsernameOrPasswordNullException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public UsernameOrPasswordNullException(String msg) {
        super(msg);
    }
}
