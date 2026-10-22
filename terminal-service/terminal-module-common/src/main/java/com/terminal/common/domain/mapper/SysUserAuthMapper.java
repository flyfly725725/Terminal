package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.terminal.common.domain.entity.SysUserAuthDO;
import com.terminal.common.enums.auth.AuthType;

import java.time.LocalDateTime;

/**
 * 用户认证方式 Mapper
 *
 * @Author: Smile
 * @Create: 26-6-30 10:30
 */
public interface SysUserAuthMapper extends BaseMapper<SysUserAuthDO> {

    /**
     * 根据认证类型和认证标识查询。
     *
     * @param authType 认证类型
     * @param authId 认证标识
     * @return 认证记录
     */
    default SysUserAuthDO findByAuthTypeAndAuthId(String authType, String authId) {
        LambdaQueryWrapper<SysUserAuthDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserAuthDO::getAuthType, authType)
                .eq(SysUserAuthDO::getAuthId, authId);
        return selectOne(wrapper);
    }

    /**
     * 根据用户名查询（USERNAME 类型）。
     *
     * @param username 用户名
     * @return 认证记录
     */
    default SysUserAuthDO findByUsername(String username) {
        return findByAuthTypeAndAuthId("USERNAME", username);
    }

    /**
     * 根据用户UUID查询认证记录。
     *
     * @param userUuid 用户UUID
     * @param authType 认证类型
     * @return 认证记录
     */
    default SysUserAuthDO findByUserUuidAndAuthType(String userUuid, String authType) {
        LambdaQueryWrapper<SysUserAuthDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserAuthDO::getUserUuid, userUuid)
                .eq(SysUserAuthDO::getAuthType, authType);
        return selectOne(wrapper);
    }

    /**
     * 更新密码。
     *
     * @param username 用户名
     * @param password 新密码（已加密）
     * @return 更新行数
     */
    default int updatePassword(String username, String password) {
        return 0;
    }

    /**
     * 按邮箱读取用户认证记录。
     *
     * @param email 邮箱
     * @return 用户认证方式实体类
     */
    default SysUserAuthDO findByEmail(String email) {
        LambdaQueryWrapper<SysUserAuthDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserAuthDO::getAuthType, AuthType.EMAIL)
                .eq(SysUserAuthDO::getAuthId, email);
        return selectOne(wrapper);
    }
}
