package com.terminal.auth.service;

/**
 * @author smile
 * @create 26-7-1 9:21
 * @description 密码服务
 */
public interface PasswordService {

    /**
     * 密码校验
     *
     * @param credential 密码
     * @param encodedPassword 加密后的密码
     * @return 密码匹配结果
     */
    boolean matches(String credential, String encodedPassword);

}
