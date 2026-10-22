package com.terminal.mp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * @author smile
 * @description 小程序端 Spring Security 配置 — 关闭默认认证，由 Sa-Token 接管
 */
@Configuration
@EnableWebSecurity
public class MpSecurityConfig {

    /**
     * 关闭 Spring Security 默认认证，所有请求放行。
     *
     * @param http HTTP安全配置
     * @return HTTP安全过滤器链
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                .anyRequest().permitAll();
        return http.build();
    }
}
