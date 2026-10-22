package com.terminal.auth.service;

import com.terminal.common.domain.entity.SysRoleDO;

import java.util.List;

/**
 * 角色服务接口
 *
 * @Author: Smile
 * @Create: 26-7-9 19:03
 */
public interface SysRoleService {

    /**
     * 查询所有角色。
     *
     * @return 角色列表
     */
    List<SysRoleDO> findAllRoles();

    /**
     * 校验角色存在后为用户分配角色，避免重复建立关联。
     *
     * @param userUuid 用户UUID
     * @param roleKey 角色标识
     */
    void assignRoleToUser(String userUuid, String roleKey);

    /**
     * 校验角色存在后移除用户与该角色的关联。
     *
     * @param userUuid 用户UUID
     * @param roleKey 角色标识
     */
    void removeRoleFromUser(String userUuid, String roleKey);

    /**
     * 读取用户关联的角色，供认证和权限校验使用。
     *
     * @param userUuid 用户UUID
     * @return 角色列表
     */
    List<SysRoleDO> getUserRoles(String userUuid);
}
