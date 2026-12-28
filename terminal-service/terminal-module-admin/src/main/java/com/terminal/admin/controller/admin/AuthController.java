package com.terminal.admin.controller.admin;

import com.terminal.admin.model.vo.auth.LoginReqVO;
import com.terminal.admin.model.vo.auth.LoginRspVO;
import com.terminal.admin.model.vo.auth.RegisterReqVO;
import com.terminal.admin.model.vo.auth.SendCodeReqVO;
import com.terminal.admin.model.vo.user.UpdateAdminUserPasswordReqVO;
import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.model.dto.RegisterDTO;
import com.terminal.auth.model.dto.SendCodeDTO;
import com.terminal.auth.model.dto.UpdatePasswordDTO;
import com.terminal.auth.service.AuthService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.enums.auth.AuthType;
import com.terminal.common.enums.auth.SessionClientTypeEnum;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;


/**
 * @author smile
 * @create 26-6-29 17:00
 */


@Tag(name = "认证模块")
@Slf4j
@RestController
@RequestMapping("/admin/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    /**
     * 登录。
     *
     * @param reqVO 登录请求 VO
     * @param request HTTP请求
     * @return 登录结果
     */
    @PostMapping("/login")
    @Operation(summary = "登录")
    @ApiOperationLog(description = "登录", logResult = false)
    @RateLimiter(key = "auth:login", time = 60, count = 10, failOpen = false)
    public Result<LoginRspVO> login(@RequestBody @Validated LoginReqVO reqVO, HttpServletRequest request) {

        LoginRequest loginRequest = LoginRequest.builder()
                .type(AuthType.EMAIL)
                .principal(reqVO.getUsername())
                .credential(reqVO.getPassword())
                .clientType(SessionClientTypeEnum.ADMIN.name())
                .request(request)
                .build();

        String token = authService.login(loginRequest);

        return Result.success(new LoginRspVO(token));
    }


    /**
     * 登出。
     *
     * @return 退出登录结果
     */
    @PostMapping("/logout")
    @Operation(summary = "登出")
    @ApiOperationLog(description = "登出")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    /**
     * 修改用户密码。
     *
     * @param adminUserPasswordReqVO 修改用户密码 VO
     * @return 响应参数工具类
     */
    @PostMapping("/password/update")
    @Operation(summary = "修改用户密码")
    @ApiOperationLog(description = "修改用户密码")
    @RateLimiter(key = "auth:password:update", time = 600, count = 5, failOpen = false)
    public Result updatePassword(@RequestBody @Validated UpdateAdminUserPasswordReqVO adminUserPasswordReqVO) {

        UpdatePasswordDTO updatePasswordDTO = UpdatePasswordDTO.builder()
                .type(AuthType.EMAIL)
                .email(adminUserPasswordReqVO.getEmail())
                .password(adminUserPasswordReqVO.getPassword())
                .rePassword(adminUserPasswordReqVO.getRePassword())
                .build();

        return authService.updatePassword(updatePasswordDTO);
    }

    /**
     * 注册。
     *
     * @param registerReqVO 用户注册请求
     * @param request HTTP请求
     * @return 响应参数工具类
     */
    @PostMapping("/register")
    @Operation(summary = "注册")
    @ApiOperationLog(description = "注册")
    @RateLimiter(key = "auth:register", time = 600, count = 5, failOpen = false)
    public Result register(@RequestBody @Validated RegisterReqVO registerReqVO, HttpServletRequest request) {

        RegisterDTO registerDTO = RegisterDTO.builder()
                .type(AuthType.EMAIL)
                .email(registerReqVO.getEmail())
                .code(registerReqVO.getCode())
                .password(registerReqVO.getPassword())
                .request(request)
                .build();
        return authService.register(registerDTO);
    }

    /**
     * 发送验证码。
     *
     * @param sendCodeReqVO 发送邮箱验证码请求
     * @return 响应参数工具类
     */
    @PostMapping("/sendCode")
    @Operation(summary = "发送验证码")
    @ApiOperationLog(description = "发送验证码")
    @RateLimiter(key = "auth:code:send", time = 600, count = 5, failOpen = false)
    public Result sendCode(@RequestBody @Validated SendCodeReqVO sendCodeReqVO) {

        SendCodeDTO codeDTO = SendCodeDTO.builder()
                .type(AuthType.EMAIL)
                .email(sendCodeReqVO.getEmail())
                .build();

        return authService.sendCode(codeDTO);
    }

}
