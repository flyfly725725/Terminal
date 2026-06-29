package com.terminal.mp.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author smile
 * @create 26-6-29
 * @description 小程序端 Sa-Token 配置类（共用 StpUtil）
 */
@Configuration
public class MpSaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 小程序端拦截器
        registry.addInterceptor(new SaInterceptor(handle -> {
            SaRouter.match("/mp/**")
                    .notMatch("/mp/auth/login")
                    .check(StpUtil::checkLogin);
        })).addPathPatterns("/**");
    }
}
