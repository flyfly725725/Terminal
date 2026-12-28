package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.terminal.admin.service.AdminFileService;
import com.terminal.admin.model.vo.user.CreatorUpdateUserReqVO;
import com.terminal.admin.model.vo.user.SendCreatorEmailCodeReqVO;
import com.terminal.admin.model.vo.user.UpdateCreatorUserPasswordReqVO;
import com.terminal.admin.service.AdminUserService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author smile
 * @create 26-7-14 10:31
 * 用户模块
 */

@RestController
@RequestMapping("/creator/user")
@Tag(name = "用户模块")
@SaCheckRole(value = {"CREATOR", "READER"}, mode = SaMode.OR)
public class CreatorUserController {

    @Autowired
    private AdminUserService userService;

    @Autowired
    private AdminFileService fileService;

    /**
     * 获取当前登录用户信息。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/info")
    @Operation(summary = "获取用户信息")
    @ApiOperationLog(description = "获取用户信息")
    public Result getUserInfo() {
        return userService.findUserInfo();
    }

    /**
     * 发送邮箱换绑验证码。
     *
     * @param reqVO 创作者发送邮箱换绑验证码请求
     * @return 响应参数工具类
     */
    @PostMapping("/email/code/send")
    @Operation(summary = "发送邮箱换绑验证码")
    @ApiOperationLog(description = "发送邮箱换绑验证码")
    @RateLimiter(key = "creator:email:code:send", time = 600, count = 5, failOpen = false)
    public Result sendEmailChangeCode(@Validated @RequestBody SendCreatorEmailCodeReqVO reqVO) {
        return userService.sendCreatorEmailChangeCode(reqVO);
    }

    /**
     * 修改用户信息。
     *
     * @param reqVO 创作者修改用户信息请求
     * @return 响应参数工具类
     */
    @PostMapping("/update")
    @Operation(summary = "修改用户信息")
    @ApiOperationLog(description = "修改用户信息")
    public Result updateUser(@Validated @RequestBody CreatorUpdateUserReqVO reqVO) {
        return userService.updateCreatorUser(reqVO);
    }

    /**
     * 上传个人头像。
     *
     * @param file 上传文件
     * @return 响应参数工具类
     */
    @PostMapping("/avatar/upload")
    @Operation(summary = "上传个人头像")
    @ApiOperationLog(description = "上传个人头像")
    @RateLimiter(key = "creator:avatar:upload", time = 60, count = 10, failOpen = false)
    public Result uploadAvatar(@RequestParam MultipartFile file) {
        return fileService.uploadFile(file);
    }

    /**
     * 修改密码。
     *
     * @param reqVO 创作者修改密码请求
     * @return 响应参数工具类
     */
    @PostMapping("/password/update")
    @Operation(summary = "修改密码")
    @ApiOperationLog(description = "修改创作者密码")
    @RateLimiter(key = "creator:password:update", time = 600, count = 5, failOpen = false)
    public Result updatePassword(@Validated @RequestBody UpdateCreatorUserPasswordReqVO reqVO) {
        return userService.updateCreatorUserPassword(reqVO);
    }
}
