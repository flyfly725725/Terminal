package com.terminal.admin.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.terminal.admin.model.vo.auth.LoginReqVO;
import com.terminal.admin.model.vo.auth.LoginRspVO;
import com.terminal.common.domain.entity.UserDO;
import com.terminal.common.domain.mapper.UserMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author smile
 * @create 26-6-29 17:00
 */

@RestController
@Api(tags = "认证模块")
@Slf4j
public class AuthController {

    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 登录
     *
     * @param reqVO 登录请求
     * @return token
     */
    @PostMapping("/login")
    @ApiOperation(value = "登录")
    public Result<LoginRspVO> login(@RequestBody @Validated LoginReqVO reqVO) {
        // 1. 查询用户
        UserDO user = userMapper.findByUsername(reqVO.getUsername());
        if (user == null) {
            return Result.error(ResultCodeEnum.USERNAME_OR_PWD_ERROR);
        }

        // 2. 校验密码
        if (!passwordEncoder.matches(reqVO.getPassword(), user.getPassword())) {
            return Result.error(ResultCodeEnum.USERNAME_OR_PWD_ERROR);
        }

        // 3. Sa-Token 登录（传入用户 ID）
        StpUtil.login(user.getId());

        // 4. 返回 token
        log.info("用户登录成功: {}", user.getUsername());
        return Result.success(new LoginRspVO(StpUtil.getTokenValue()));
    }

}
