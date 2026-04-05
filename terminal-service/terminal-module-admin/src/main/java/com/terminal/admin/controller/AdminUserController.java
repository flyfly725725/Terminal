package com.terminal.admin.controller;

import com.terminal.admin.model.vo.user.UpdateAdminUserPasswordReqVO;
import com.terminal.admin.service.AdminUserService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: AdminUserController
 * Package: com.terminal.weblog.admin.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-6-25 22:24
 * @Version 1.0
 */
@RestController
@RequestMapping("/admin")
@Slf4j
@Api(tags = "后台用户模块")
public class AdminUserController {

    @Autowired
    private AdminUserService userService;

    /**
     * 修改用户密码
     * @param adminUserPasswordReqVO
     * @return R
     */
    @PostMapping("/password/update")
    @ApiOperation("修改用户密码")
    @ApiOperationLog(description = "修改用户密码")
    public Result updatePassword(@RequestBody @Validated UpdateAdminUserPasswordReqVO adminUserPasswordReqVO){
        return userService.updatePassword(adminUserPasswordReqVO);
    }

    /**
     * 获取用户信息
     * @return R
     */
    @PostMapping("/user/info")
    @ApiOperation(value = "获取用户信息")
    @ApiOperationLog(description = "获取用户信息")
    public Result getUserInfo(){
        return userService.findUserInfo();
    }
}
