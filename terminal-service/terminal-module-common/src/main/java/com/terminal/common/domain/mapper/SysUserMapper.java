package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.terminal.common.domain.entity.SysUserDO;

import java.time.LocalDateTime;

/**
 * 用户信息 Mapper
 *
 * @Author: Smile
 * @Create: 26-6-30 10:00
 */
public interface SysUserMapper extends BaseMapper<SysUserDO> {

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    default SysUserDO findByUsername(String username) {
        LambdaQueryWrapper<SysUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserDO::getUserName, username);
        return selectOne(wrapper);
    }

    /**
     * 更新用户最后登录IP
     *
     * @param uuid    用户UUID
     * @param loginIp 登录IP
     * @return 更新行数
     */
    default int updateLoginIp(String uuid, String loginIp) {
        LambdaUpdateWrapper<SysUserDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(SysUserDO::getLoginIp, loginIp);
        wrapper.set(SysUserDO::getUpdateTime, LocalDateTime.now());
        wrapper.eq(SysUserDO::getUuid, uuid);
        return update(null, wrapper);
    }
}
