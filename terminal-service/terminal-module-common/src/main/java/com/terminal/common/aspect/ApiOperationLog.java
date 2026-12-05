package com.terminal.common.aspect;

import java.lang.annotation.*;

/**
 * ClassName: ApiOperationLog
 * Package: com.terminal.weblog.common.aspect
 * Description:
 *
 * @Author: Smile
 * @Create: 25-4-16 21:37
 * @Version 1.0
 */
@Retention(RetentionPolicy.RUNTIME) //注解在运行时可用
@Target({ElementType.METHOD}) //注解使用在方法上
@Documented //文档生成时，保留该注解
public @interface ApiOperationLog {

    /**
     * 声明接口的业务功能，供操作日志输出使用。
     *
     * @return 接口业务功能说明
     */
    String description() default "";

    /**
     * 是否在接口操作日志中记录出参，涉及临时密码等敏感返回值时应关闭。
     *
     * @return 是否记录出参
     */
    boolean logResult() default true;
}
