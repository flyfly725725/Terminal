package com.terminal.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2WebMvc;

/**
 * ClassName: Knife4jAdminConfig
 * Package: com.terminal.weblog.web.config
 * Description:
 *  Knife4j 配置 (API 文档配置)
 * @Author: Smile
 * @Create: 25-4-19 21:25
 * @Version 1.0
 */


@Configuration
@EnableSwagger2WebMvc
@Profile("dev") // 只在 dev 环境中开启
public class Knife4jConfig {

    /**
     * 注册接口文档分组，供调试和查看所属模块的接口。
     *
     * @return 接口文档分组配置
     */
    @Bean("webApi")
    public Docket createApiDoc() {
        Docket docket = new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(buildApiInfo())
                // 分组名称
                .groupName("Web 前台接口")
                .select()
                // 这里指定 Controller 扫描包路径
                .apis(RequestHandlerSelectors.basePackage("com.terminal.web.controller")
                        .or(RequestHandlerSelectors.basePackage("com.terminal.admin.controller")))
                .paths(PathSelectors.any())
                .build();
        return docket;
    }

    /**
     * 配置接口文档的标题、说明和版本信息。
     *
     * @return 接口文档基础信息
     */
    private ApiInfo buildApiInfo() {
        return new ApiInfoBuilder()
                .title("Terminal 前台接口文档") // 标题
                .description("Terminal 是一款由 Spring Boot + Vue 3.2 + Vite 4.3 开发的前后端分离博客系统") // 描述
                .termsOfServiceUrl("https://www.terminal.com/") // API 服务条款
                .contact(new Contact("By-Fly", "https://www.terminal.com", "2323426000@qq.com")) // 联系方式
                .version("1.0") // 版本号
                .build();
    }
}