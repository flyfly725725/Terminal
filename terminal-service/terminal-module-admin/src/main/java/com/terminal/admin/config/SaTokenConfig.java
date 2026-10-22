package com.terminal.admin.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author smile
 * @create 26-6-29 16:50
 * @description SaToken配置类
 */

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    /**
     * 注册接口登录校验拦截器，按当前模块配置的路径校验会话。
     *
     * @param registry MVC拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            //拦截路径
            SaRouter.match("/admin/**")
                    .match("/creator/**")
                    .notMatch("/admin/auth/**")
                    .check(StpUtil::checkLogin);
        })).addPathPatterns("/**");
    }
}
