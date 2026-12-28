package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.role.*;
import com.terminal.admin.service.AdminRoleService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

/**
 * ClassName: AdminRoleController
 * Package: com.terminal.admin.controller.admin
 * Description: 后台角色管理
 *
 * @Author: Smile
 * @Create: 25-7-13
 * @Version 1.0
 */
@RestController
@RequestMapping("/admin")
@Slf4j
@Tag(name = "后台角色管理")
@SaCheckRole("ADMIN")
public class AdminRoleController {

    @Resource
    private AdminRoleService adminRoleService;

    /**
     * 角色分页列表。
     *
     * @param reqVO 角色分页查询请求
     * @return 分页查询响应参数工具类
     */
    @PostMapping("/role/list")
    @Operation(summary = "角色分页列表")
    @ApiOperationLog(description = "角色分页列表")
    public PageResult findRolePageList(@RequestBody @Valid FindRolePageListReqVO reqVO) {
        return adminRoleService.findRolePageList(reqVO);
    }

    /**
     * 角色详情。
     *
     * @param reqVO 删除角色请求
     * @return 响应参数工具类
     */
    @PostMapping("/role/detail")
    @Operation(summary = "角色详情")
    @ApiOperationLog(description = "获取角色详情")
    public Result findRoleDetail(@RequestBody @Valid DeleteRoleReqVO reqVO) {
        return adminRoleService.findRoleDetail(reqVO.getId());
    }

    /**
     * 新增角色。
     *
     * @param reqVO 新增角色请求
     * @return 响应参数工具类
     */
    @PostMapping("/role/add")
    @Operation(summary = "新增角色")
    @ApiOperationLog(description = "新增角色")
    public Result addRole(@RequestBody @Valid AddRoleReqVO reqVO) {
        return adminRoleService.addRole(reqVO);
    }

    /**
     * 更新角色。
     *
     * @param reqVO 更新角色请求
     * @return 响应参数工具类
     */
    @PostMapping("/role/update")
    @Operation(summary = "更新角色")
    @ApiOperationLog(description = "更新角色信息")
    public Result updateRole(@RequestBody @Valid UpdateRoleReqVO reqVO) {
        return adminRoleService.updateRole(reqVO);
    }

    /**
     * 删除角色。
     *
     * @param reqVO 删除角色请求
     * @return 响应参数工具类
     */
    @PostMapping("/role/delete")
    @Operation(summary = "删除角色")
    @ApiOperationLog(description = "删除角色")
    public Result deleteRole(@RequestBody @Valid DeleteRoleReqVO reqVO) {
        return adminRoleService.deleteRole(reqVO);
    }

    /**
     * 分配角色给用户。
     *
     * @param reqVO 分配角色请求
     * @return 响应参数工具类
     */
    @PostMapping("/role/assign")
    @Operation(summary = "分配角色")
    @ApiOperationLog(description = "分配角色给用户")
    public Result assignRoleToUser(@RequestBody @Valid AssignRoleReqVO reqVO) {
        return adminRoleService.assignRoleToUser(reqVO);
    }

    /**
     * 移除用户角色。
     *
     * @param reqVO 移除角色请求
     * @return 响应参数工具类
     */
    @PostMapping("/role/remove")
    @Operation(summary = "移除角色")
    @ApiOperationLog(description = "移除用户角色")
    public Result removeRoleFromUser(@RequestBody @Valid RemoveRoleReqVO reqVO) {
        return adminRoleService.removeRoleFromUser(reqVO);
    }
}
