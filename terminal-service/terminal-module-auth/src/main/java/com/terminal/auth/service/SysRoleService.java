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
     * 查询所有角色
     *
     * @return 角色列表
     */
    List<SysRoleDO> findAllRoles();

    /**
     * 给用户分配角色
     *
     * @param userUuid 用户UUID
     * @param roleKey  角色标识
     */
    void assignRoleToUser(String userUuid, String roleKey);

    /**
     * 移除用户角色
     *
     * @param userUuid 用户UUID
     * @param roleKey  角色标识
     */
    void removeRoleFromUser(String userUuid, String roleKey);

    /**
     * 查询用户拥有的角色列表
     *
     * @param userUuid 用户UUID
     * @return 角色列表
     */
    List<SysRoleDO> getUserRoles(String userUuid);
}
