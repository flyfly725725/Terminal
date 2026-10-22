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
     * 角色分页列表。
     *
     * @param reqVO 角色分页查询请求
     * @return 分页查询响应参数工具类
     */
    PageResult findRolePageList(FindRolePageListReqVO reqVO);

    /**
     * 角色详情。
     *
     * @param id 角色ID
     * @return 响应参数工具类
     */
    Result findRoleDetail(String id);

    /**
     * 新增角色。
     *
     * @param reqVO 新增角色请求
     * @return 响应参数工具类
     */
    Result addRole(AddRoleReqVO reqVO);

    /**
     * 更新角色。
     *
     * @param reqVO 更新角色请求
     * @return 响应参数工具类
     */
    Result updateRole(UpdateRoleReqVO reqVO);

    /**
     * 删除角色。
     *
     * @param reqVO 删除角色请求
     * @return 响应参数工具类
     */
    Result deleteRole(DeleteRoleReqVO reqVO);

    /**
     * 分配角色给用户。
     *
     * @param reqVO 分配角色请求
     * @return 响应参数工具类
     */
    Result assignRoleToUser(AssignRoleReqVO reqVO);

    /**
     * 移除用户角色。
     *
     * @param reqVO 移除角色请求
     * @return 响应参数工具类
     */
    Result removeRoleFromUser(RemoveRoleReqVO reqVO);
}
