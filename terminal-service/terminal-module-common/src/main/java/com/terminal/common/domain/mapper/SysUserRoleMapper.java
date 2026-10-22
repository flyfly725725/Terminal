package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.terminal.common.domain.entity.SysRoleDO;
import com.terminal.common.domain.entity.SysUserRoleDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户角色关联 Mapper
 *
 * @Author: Smile
 * @Create: 26-7-9 19:03
 */
public interface SysUserRoleMapper extends BaseMapper<SysUserRoleDO> {

    /**
     * 根据用户UUID查询角色列表。
     *
     * @param userUuid 用户UUID
     * @return 角色列表
     */
    List<SysRoleDO> selectRolesByUserUuid(@Param("userUuid") String userUuid);

    /**
     * 根据用户UUID查询角色标识列表。
     *
     * @param userUuid 用户UUID
     * @return 角色标识列表
     */
    List<String> selectRoleKeysByUserUuid(@Param("userUuid") String userUuid);

    /**
     * 批量查询用户角色关联关系。
     *
     * @param userUuids 用户UUID列表
     * @return 用户角色关联列表
     */
    List<SysUserRoleDO> selectByUserUuids(@Param("userUuids") List<String> userUuids);
}
