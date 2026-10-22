package com.terminal.auth.service;

/**
 * @author smile
 * @create 26-7-1 9:21
 * @description 密码服务
 */
public interface PasswordService {

    /**
     * 比对用户输入的原始密码与已保存的加密密码。
     *
     * @param credential 原始密码
     * @param encodedPassword 加密后的密码
     * @return 原始密码是否与已保存的加密密码匹配
     */
    boolean matches(String credential, String encodedPassword);

}
