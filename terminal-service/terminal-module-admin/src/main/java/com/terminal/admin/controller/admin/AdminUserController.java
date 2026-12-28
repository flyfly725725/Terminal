package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.user.*;
import com.terminal.admin.service.AdminUserService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * ClassName: AdminUserController
 * Package: com.terminal.admin.controller.admin
 * Description: 后台用户管理
 *
 * @Author: Smile
 * @Create: 25-6-25 22:24
 * @Version 1.0
 */
@RestController
@RequestMapping("/admin")
@Slf4j
@Tag(name = "后台用户模块")
@SaCheckRole("ADMIN")
public class AdminUserController {

    @Autowired
    private AdminUserService userService;

    /**
     * 获取当前登录用户信息。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/user/info")
    @Operation(summary = "获取用户信息")
    @ApiOperationLog(description = "获取用户信息")
    public Result getUserInfo() {
        return userService.findUserInfo();
    }

    /**
     * 用户分页列表。
     *
     * @param reqVO 用户分页查询请求
     * @return 分页查询响应参数工具类
     */
    @PostMapping("/user/list")
    @Operation(summary = "用户分页列表")
    @ApiOperationLog(description = "用户分页列表")
    public PageResult findUserPageList(@RequestBody @Valid FindUserPageListReqVO reqVO) {
        return userService.findUserPageList(reqVO);
    }

    /**
     * 用户详情。
     *
     * @param reqVO 删除用户请求
     * @return 响应参数工具类
     */
    @PostMapping("/user/detail")
    @Operation(summary = "用户详情")
    @ApiOperationLog(description = "获取用户详情")
    public Result findUserDetail(@RequestBody @Valid DeleteUserReqVO reqVO) {
        return userService.findUserDetail(reqVO.getUuid());
    }

    /**
     * 新增用户。
     *
     * @param reqVO 新增用户请求
     * @return 响应参数工具类
     */
    @PostMapping("/user/add")
    @Operation(summary = "新增用户")
    @ApiOperationLog(description = "新增用户")
    public Result addUser(@RequestBody @Valid AddUserReqVO reqVO) {
        return userService.addUser(reqVO);
    }

    /**
     * 更新用户。
     *
     * @param reqVO 更新用户请求
     * @return 响应参数工具类
     */
    @PostMapping("/user/update")
    @Operation(summary = "更新用户")
    @ApiOperationLog(description = "更新用户信息")
    public Result updateUser(@RequestBody @Valid UpdateUserReqVO reqVO) {
        return userService.updateUser(reqVO);
    }

    /**
     * 删除用户。
     *
     * @param reqVO 删除用户请求
     * @return 响应参数工具类
     */
    @PostMapping("/user/delete")
    @Operation(summary = "删除用户")
    @ApiOperationLog(description = "删除用户")
    public Result deleteUser(@RequestBody @Valid DeleteUserReqVO reqVO) {
        return userService.deleteUser(reqVO);
    }

    /**
     * 更新用户状态（冻结/解冻）。
     *
     * @param reqVO 更新用户状态请求（冻结/解冻）
     * @return 响应参数工具类
     */
    @PostMapping("/user/state/update")
    @Operation(summary = "更新用户状态")
    @ApiOperationLog(description = "更新用户状态")
    public Result updateUserState(@RequestBody @Valid UpdateUserStateReqVO reqVO) {
        return userService.updateUserState(reqVO);
    }

    /**
     * 重置指定用户密码为随机临时密码并强制下线。
     *
     * @param reqVO 管理员重置用户密码请求
     * @return 包含重置后临时密码的响应结果
     */
    @PostMapping("/user/password/reset")
    @Operation(summary = "重置用户密码")
    @ApiOperationLog(description = "重置用户密码", logResult = false)
    public Result resetUserPassword(@RequestBody @Valid ResetUserPasswordReqVO reqVO) {
        return userService.resetUserPassword(reqVO);
    }
}
