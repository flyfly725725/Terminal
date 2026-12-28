package com.terminal.web.config;

import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * 开发环境的前台接口文档配置。
 */
@Configuration
@Profile("dev")
public class Knife4jConfig {

    /**
     * 注册接口文档分组，供调试和查看所属模块的接口。
     *
     * @return 接口文档分组配置
     */
    @Bean("webApi")
    public GroupedOpenApi createApiDoc() {
        return GroupedOpenApi.builder()
                .group("web")
                .displayName("Web 前台接口")
                .packagesToScan("com.terminal.web.controller")
                .addOpenApiCustomizer(openApi -> openApi.info(buildApiInfo()))
                .build();
    }

    /**
     * 配置接口文档的标题、说明和版本信息。
     *
     * @return 接口文档基础信息
     */
    private Info buildApiInfo() {
        return new Info()
                .title("Terminal 前台接口文档")
                .description("Terminal 博客的前台接口")
                .termsOfService("https://www.terminal.com/")
                .contact(new Contact().name("By-Fly").url("https://www.terminal.com").email("2323426000@qq.com"))
                .version("1.0");
    }
}
