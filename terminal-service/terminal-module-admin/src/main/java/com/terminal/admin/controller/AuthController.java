package com.terminal.admin.controller;

import com.terminal.admin.model.vo.auth.LoginReqVO;
import com.terminal.admin.model.vo.auth.LoginRspVO;
import com.terminal.admin.model.vo.user.UpdateAdminUserPasswordReqVO;
import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.model.dto.UpdatePasswordDTO;
import com.terminal.auth.service.AuthService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.enums.auth.AuthType;
import com.terminal.common.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;


/**
 * @author smile
 * @create 26-6-29 17:00
 */


@Api(tags = "认证模块")
@Slf4j
@RestController
@RequestMapping("/admin/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    /**
     * 登录
     *
     * @param reqVO 登录请求
     * @return token
     */
    @PostMapping("/login")
    @ApiOperation(value = "登录")
    @ApiOperationLog(description = "登录")
    public Result<LoginRspVO> login(@RequestBody @Validated LoginReqVO reqVO, HttpServletRequest request) {

        LoginRequest loginRequest = new LoginRequest(AuthType.EMAIL, reqVO.getUsername(), reqVO.getPassword(), request);

        String token = authService.login(loginRequest);

        return Result.success(new LoginRspVO(token));
    }


    /**
     * 登出
     *
     * @return
     */
    @PostMapping("/logout")
    @ApiOperation(value = "登出")
    @ApiOperationLog(description = "登出")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    /**
     * 修改用户密码
     *
     * @param adminUserPasswordReqVO
     * @return R
     */
    @PostMapping("/password/update")
    @ApiOperation("修改用户密码")
    @ApiOperationLog(description = "修改用户密码")
    public Result updatePassword(@RequestBody @Validated UpdateAdminUserPasswordReqVO adminUserPasswordReqVO) {

        UpdatePasswordDTO updatePasswordDTO = new UpdatePasswordDTO();
        updatePasswordDTO.setType(AuthType.EMAIL);
        BeanUtils.copyProperties(adminUserPasswordReqVO, updatePasswordDTO);

        return authService.updatePassword(updatePasswordDTO);
    }

}
