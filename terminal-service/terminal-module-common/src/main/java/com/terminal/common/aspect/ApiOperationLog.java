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
@Documented //文档生成时，保留该注�?
public @interface ApiOperationLog {

    /**
     * API 功能描述
     *
     * @return
     */
    String description() default "";
}
