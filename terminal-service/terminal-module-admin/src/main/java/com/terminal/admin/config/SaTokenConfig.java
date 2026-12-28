package com.terminal.admin.config;

import cn.dev33.satoken.filter.SaTokenContextFilterForJakartaServlet;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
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
     * 让原有的 Sa-Token 过滤器在容器转发到错误处理入口时也初始化请求上下文。
     *
     * @return Sa-Token 过滤器注册后处理器
     */
    @Bean
    public static BeanPostProcessor saTokenContextDispatcherTypes() {
        return new BeanPostProcessor() {
            /**
             * 在容器注册过滤器前加入错误派发，保留普通和异步请求的上下文初始化。
             *
             * @param bean 当前初始化的 Spring Bean
             * @param beanName Bean 的注册名称
             * @return 原 Bean 实例
             */
            @Override
            public Object postProcessBeforeInitialization(Object bean, String beanName) {
                if (bean instanceof FilterRegistrationBean<?> registration
                        && registration.getFilter() instanceof SaTokenContextFilterForJakartaServlet) {
                    registration.setDispatcherTypes(DispatcherType.REQUEST, DispatcherType.ASYNC, DispatcherType.ERROR);
                }
                return bean;
            }
        };
    }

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
