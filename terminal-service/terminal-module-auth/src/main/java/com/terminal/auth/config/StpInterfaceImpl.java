package com.terminal.auth.config;

import cn.dev33.satoken.stp.StpInterface;
import com.terminal.common.domain.mapper.SysUserRoleMapper;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 权限认证接口实现
 *
 * @Author: Smile
 * @Create: 26-7-9 19:03
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 返回指定账号 id 所拥有的权限码集合
     * 暂不使用权限，返回空集合。
     *
     * @param loginId 登录账号ID
     * @param loginType 登录类型
     * @return 指定账号 id 所拥有的权限码集合集合
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return Collections.emptyList();
    }

    /**
     * 返回指定账号 id 所拥有的角色标识集合。
     *
     * @param loginId 登录账号ID
     * @param loginType 登录类型
     * @return 指定账号 id 所拥有的角色标识集合集合
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return sysUserRoleMapper.selectRoleKeysByUserUuid((String) loginId);
    }
}
