package com.terminal.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色枚举
 */
@Getter
@AllArgsConstructor
public enum RoleEnum {

    /**
     * 管理员
     */
    ADMIN("ADMIN", "管理员"),

    /**
     * 创作者
     */
    CREATOR("CREATOR", "创作者"),

    /**
     * 阅读者
     */
    READER("READER", "阅读者"),

    ;

    /**
     * 角色标识
     */
    private final String roleKey;

    /**
     * 角色名称
     */
    private final String roleName;

    /**
     * 根据角色标识获取枚举。
     *
     * @param roleKey 角色标识
     * @return 角色枚举
     */
    public static RoleEnum getByRoleKey(String roleKey) {
        for (RoleEnum role : values()) {
            if (role.getRoleKey().equals(roleKey)) {
                return role;
            }
        }
        return null;
    }
}
