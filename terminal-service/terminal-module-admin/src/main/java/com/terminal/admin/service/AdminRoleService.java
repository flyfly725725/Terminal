package com.terminal.admin.service;

import com.terminal.admin.model.vo.role.*;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;

/**
 * ClassName: AdminRoleService
 * Package: com.terminal.admin.service
 * Description: 后台角色管理服务
 *
 * @Author: Smile
 * @Create: 25-7-13
 * @Version 1.0
 */
public interface AdminRoleService {

    /**
     * 角色分页列表
     */
    PageResult findRolePageList(FindRolePageListReqVO reqVO);

    /**
     * 角色详情
     */
    Result findRoleDetail(String id);

    /**
     * 新增角色
     */
    Result addRole(AddRoleReqVO reqVO);

    /**
     * 更新角色
     */
    Result updateRole(UpdateRoleReqVO reqVO);

    /**
     * 删除角色
     */
    Result deleteRole(DeleteRoleReqVO reqVO);

    /**
     * 分配角色给用户
     */
    Result assignRoleToUser(AssignRoleReqVO reqVO);

    /**
     * 移除用户角色
     */
    Result removeRoleFromUser(RemoveRoleReqVO reqVO);
}
