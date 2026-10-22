package com.terminal.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author smile
 */
@SpringBootApplication
@ComponentScan({"com.terminal.*"})
@EnableScheduling // 启用定时任务
@EnableAsync // 启用异步任务
public class TerminalWebApplication {

    /**
     * 启动博客后端应用，加载各业务模块的组件。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(TerminalWebApplication.class, args);
    }

}
