package com.terminal.auth.service;

import com.terminal.common.domain.entity.SysUserDO;

/**
 * @author smile
 * @create 26-7-1 9:43
 * @description 用户服务
 */
public interface UserService {

    /**
     * 按用户UUID读取用户资料，供登录会话和身份校验使用。
     *
     * @param uuid 用户UUID
     * @return 用户基础资料
     */
    SysUserDO getByUuid(String uuid);

    /**
     * 保存用户最近一次登录所使用的IP地址。
     *
     * @param uuid 用户UUID
     * @param ipAddress IP地址
     */
    void updateLoginIp(String uuid, String ipAddress);

    /**
     * 保存新用户的基础资料。
     *
     * @param user 用户信息实体类
     */
    void insert(SysUserDO user);
}
