package com.terminal.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * @author: smile
 * @date: 2023-08-24 9:17
 * @description: 密码加密
 **/
@Component
public class PasswordEncoderConfig {

    /**
     * 注册 BCrypt 密码编码器，供用户密码加密与比对使用。
     *
     * @return 密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt 是一种安全且适合密码存储的哈希算法，它在进行哈希时会自动加入“盐”，增加密码的安全性。
        return new BCryptPasswordEncoder();
    }

    /**
     * 在本地运行 BCrypt 编码示例，输出示例密码的加密结果。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println(encoder.encode("123"));
    }
}
