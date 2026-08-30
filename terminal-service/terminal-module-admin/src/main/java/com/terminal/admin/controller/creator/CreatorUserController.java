package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.user.CreatorUpdateUserReqVO;
import com.terminal.admin.model.vo.user.SendCreatorEmailCodeReqVO;
import com.terminal.admin.model.vo.user.UpdateCreatorUserPasswordReqVO;
import com.terminal.admin.service.AdminUserService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author smile
 * @create 26-7-14 10:31
 * 用户模块
 */

@RestController
@RequestMapping("/creator/user")
@Api(tags = "用户模块")
@SaCheckRole("CREATOR")
public class CreatorUserController {

    @Autowired
    private AdminUserService userService;

    /**
     * 获取当前登录用户信息
     */
    @PostMapping("/info")
    @ApiOperation(value = "获取用户信息")
    @ApiOperationLog(description = "获取用户信息")
    public Result getUserInfo() {
        return userService.findUserInfo();
    }

    /**
     * 发送邮箱换绑验证码
     */
    @PostMapping("/email/code/send")
    @ApiOperation(value = "发送邮箱换绑验证码")
    @ApiOperationLog(description = "发送邮箱换绑验证码")
    @RateLimiter(key = "creator:email:code:send", time = 600, count = 5, failOpen = false)
    public Result sendEmailChangeCode(@Validated @RequestBody SendCreatorEmailCodeReqVO reqVO) {
        return userService.sendCreatorEmailChangeCode(reqVO);
    }

    /**
     * 修改用户信息
     */
    @PostMapping("/update")
    @ApiOperation(value = "修改用户信息")
    @ApiOperationLog(description = "修改用户信息")
    public Result updateUser(@Validated @RequestBody CreatorUpdateUserReqVO reqVO) {
        return userService.updateCreatorUser(reqVO);
    }

    /**
     * 修改密码
     */
    @PostMapping("/password/update")
    @ApiOperation(value = "修改密码")
    @ApiOperationLog(description = "修改创作者密码")
    @RateLimiter(key = "creator:password:update", time = 600, count = 5, failOpen = false)
    public Result updatePassword(@Validated @RequestBody UpdateCreatorUserPasswordReqVO reqVO) {
        return userService.updateCreatorUserPassword(reqVO);
    }
}
