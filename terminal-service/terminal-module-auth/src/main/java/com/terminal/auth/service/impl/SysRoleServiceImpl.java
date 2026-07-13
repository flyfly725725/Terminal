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

import javax.annotation.Resource;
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

    @Override
    public List<SysRoleDO> findAllRoles() {
        return sysRoleMapper.selectList(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoleToUser(String userUuid, String roleKey) {
        // 查询角色
        SysRoleDO role = sysRoleMapper.findByRoleKey(roleKey);
        if (role == null) {
            throw new BizException(ResultCodeEnum.SYSTEM_ERROR);
        }

        // 检查是否已分配
        Long count = sysUserRoleMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUserRoleDO>()
                        .eq(SysUserRoleDO::getUserUuid, userUuid)
                        .eq(SysUserRoleDO::getRoleId, role.getId())
        );
        if (count > 0) {
            return; // 已存在，不重复添加
        }

        // 创建关联
        SysUserRoleDO userRole = SysUserRoleDO.builder()
                .userUuid(userUuid)
                .roleId(role.getId())
                .createTime(LocalDateTime.now())
                .isDeleted(0)
                .build();
        sysUserRoleMapper.insert(userRole);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeRoleFromUser(String userUuid, String roleKey) {
        // 查询角色
        SysRoleDO role = sysRoleMapper.findByRoleKey(roleKey);
        if (role == null) {
            throw new BizException(ResultCodeEnum.SYSTEM_ERROR);
        }

        // 逻辑删除关联关系
        sysUserRoleMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUserRoleDO>()
                        .eq(SysUserRoleDO::getUserUuid, userUuid)
                        .eq(SysUserRoleDO::getRoleId, role.getId())
        );
    }

    @Override
    public List<SysRoleDO> getUserRoles(String userUuid) {
        return sysUserRoleMapper.selectRolesByUserUuid(userUuid);
    }
}
