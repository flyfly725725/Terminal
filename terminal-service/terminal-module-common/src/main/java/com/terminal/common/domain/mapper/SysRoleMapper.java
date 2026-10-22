package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.terminal.common.domain.entity.SysRoleDO;

/**
 * 角色 Mapper
 *
 * @Author: Smile
 * @Create: 26-7-9 19:03
 */
public interface SysRoleMapper extends BaseMapper<SysRoleDO> {

    /**
     * 根据角色标识查询角色。
     *
     * @param roleKey 角色标识
     * @return 角色信息
     */
    default SysRoleDO findByRoleKey(String roleKey) {
        LambdaQueryWrapper<SysRoleDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRoleDO::getRoleKey, roleKey);
        return selectOne(wrapper);
    }
}
