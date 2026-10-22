package com.terminal.admin.utils;

import cn.dev33.satoken.stp.StpUtil;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import org.springframework.stereotype.Component;

/**
 * 权限工具类
 * 用于判断用户角色和数据归属校验
 */
@Component
public class PermissionUtil {

    /**
     * 判断当前用户是否是管理员。
     *
     * @return 当前用户是否具有管理员角色
     */
    public boolean isAdmin() {
        return StpUtil.hasRole("ADMIN");
    }

    /**
     * 判断当前用户是否是创作者。
     *
     * @return 当前用户是否具有创作者角色
     */
    public boolean isCreator() {
        return StpUtil.hasRole("CREATOR");
    }

    /**
     * 获取当前用户UUID。
     *
     * @return 当前用户UUID
     */
    public String getCurrentUserId() {
        return StpUtil.getLoginIdAsString();
    }

    /**
     * 校验数据归属（非管理员只能操作自己的内容）。
     *
     * @param ownerId 数据所有者ID
     */
    public void checkOwnership(String ownerId) {
        if (isAdmin()) {
            return;
        }
        if (!getCurrentUserId().equals(ownerId)) {
            throw new BizException(ResultCodeEnum.FORBIDDEN);
        }
    }
}
