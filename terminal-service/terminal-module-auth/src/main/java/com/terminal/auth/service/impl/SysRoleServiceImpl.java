package com.terminal.auth.service.impl;

import com.terminal.auth.service.SysRoleService;
import com.terminal.common.domain.entity.SysRoleDO;
import com.terminal.common.domain.entity.SysUserRoleDO;
import com.terminal.common.domain.mapper.SysRoleMapper;
import com.terminal.common.domain.mapper.SysUserRoleMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色服务实现类
 *
 * @Author: Smile
 * @Create: 26-7-9 19:03
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Resource
    private SysRoleMapper sysRoleMapper;

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 查询所有角色。
     *
     * @return 角色实体类列表
     */
    @Override
    public List<SysRoleDO> findAllRoles() {
        return sysRoleMapper.selectList(null);
    }

    /**
     * 校验角色存在后为用户分配角色，避免重复建立关联。
     *
     * @param userUuid 用户UUID
     * @param roleKey 角色标识
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoleToUser(String userUuid, String roleKey) {
        // 检查角色是否存在
        SysRoleDO role = sysRoleMapper.findByRoleKey(roleKey);
        if (role == null) {
            throw new BizException(ResultCodeEnum.SYSTEM_ERROR);
        }

        // 检查是否已分配
        Long count = sysUserRoleMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUserRoleDO>()
                        .eq(SysUserRoleDO::getUserUuid, userUuid)
                        .eq(SysUserRoleDO::getRoleKey, roleKey)
        );
        if (count > 0) {
            return; // 已存在，不重复添加
        }

        // 创建关联
        SysUserRoleDO userRole = SysUserRoleDO.builder()
                .userUuid(userUuid)
                .roleKey(roleKey)
                .createTime(LocalDateTime.now())
                .isDeleted(0)
                .build();
        sysUserRoleMapper.insert(userRole);
    }

    /**
     * 校验角色存在后移除用户与该角色的关联。
     *
     * @param userUuid 用户UUID
     * @param roleKey 角色标识
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeRoleFromUser(String userUuid, String roleKey) {
        // 检查角色是否存在
        SysRoleDO role = sysRoleMapper.findByRoleKey(roleKey);
        if (role == null) {
            throw new BizException(ResultCodeEnum.SYSTEM_ERROR);
        }

        // 逻辑删除关联关系
        sysUserRoleMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUserRoleDO>()
                        .eq(SysUserRoleDO::getUserUuid, userUuid)
                        .eq(SysUserRoleDO::getRoleKey, roleKey)
        );
    }

    /**
     * 读取用户关联的角色，供认证和权限校验使用。
     *
     * @param userUuid 用户UUID
     * @return 角色实体类列表
     */
    @Override
    public List<SysRoleDO> getUserRoles(String userUuid) {
        return sysUserRoleMapper.selectRolesByUserUuid(userUuid);
    }
}
