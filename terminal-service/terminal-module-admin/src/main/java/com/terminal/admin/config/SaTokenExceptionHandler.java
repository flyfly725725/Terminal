package com.terminal.admin.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author smile
 * @create 26-6-29 16:55
 * @description Sa-Token 全局异常处理
 */
@Slf4j
@RestControllerAdvice
public class SaTokenExceptionHandler {

    /**
     * 未登录异常。
     *
     * @param e 异常信息
     * @return 响应参数工具类
     */
    @ExceptionHandler(NotLoginException.class)
    public Result<Void> handleNotLoginException(NotLoginException e) {
        log.warn("未登录访问 type={}", e.getType());
        if (NotLoginException.KICK_OUT.equals(e.getType())) {
            return Result.error(ResultCodeEnum.UNAUTHORIZED.getErrorCode(), "您的登录会话已被强制下线，请重新登录");
        }
        return Result.error(ResultCodeEnum.UNAUTHORIZED);
    }

    /**
     * 角色权限不足异常。
     *
     * @param e 异常信息
     * @return 响应参数工具类
     */
    @ExceptionHandler(NotRoleException.class)
    public Result handleNotRoleException(NotRoleException e) {
        log.warn("角色权限不足: {}", e.getRole());
        return Result.error(ResultCodeEnum.FORBIDDEN);
    }

    /**
     * 权限不足异常。
     *
     * @param e 异常信息
     * @return 响应参数工具类
     */
    @ExceptionHandler(NotPermissionException.class)
    public Result handleNotPermissionException(NotPermissionException e) {
        log.warn("权限不足: {}", e.getPermission());
        return Result.error(ResultCodeEnum.FORBIDDEN);
    }
}
