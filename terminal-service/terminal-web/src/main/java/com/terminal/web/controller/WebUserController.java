package com.terminal.web.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.domain.mapper.SysUserRoleMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.auth.WebUserInfoRspVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 前台用户接口
 */
@RestController
@RequestMapping("/user")
@Tag(name = "前台用户")
public class WebUserController {

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 获取前台用户信息。
     *
     * @return 前台用户信息响应
     */
    @PostMapping("/info")
    @SaCheckLogin
    @Operation(summary = "获取前台用户信息")
    @ApiOperationLog(description = "获取前台用户信息")
    public Result<WebUserInfoRspVO> findUserInfo() {
        String userUuid = StpUtil.getLoginIdAsString();
        SysUserDO user = sysUserMapper.selectById(userUuid);
        if (user == null || Integer.valueOf(1).equals(user.getIsDeleted())) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }
        return Result.success(WebUserInfoRspVO.builder()
                .uuid(user.getUuid())
                .nickname(user.getNickName())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .roles(sysUserRoleMapper.selectRoleKeysByUserUuid(userUuid))
                .build());
    }
}
