package com.terminal.mp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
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
     * 按接口文档开关限制 Knife4j 页面，业务请求由 Sa-Token 校验。
     *
     * @param http HTTP 安全配置
     * @param apiDocsEnabled 是否开放接口文档界面
     * @return HTTP安全过滤器链
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            @Value("${springdoc.swagger-ui.enabled:false}") boolean apiDocsEnabled) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> {
                    if (!apiDocsEnabled) {
                        requests.requestMatchers("/doc.html").denyAll();
                    }
                    requests.anyRequest().permitAll();
                });
        return http.build();
    }
}
