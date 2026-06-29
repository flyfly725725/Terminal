package com.terminal.mp.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.terminal.common.domain.entity.UserDO;
import com.terminal.common.domain.mapper.UserMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.auth.MpLoginReqVO;
import com.terminal.mp.model.vo.auth.MpLoginRspVO;
import com.terminal.mp.model.vo.auth.MpUserInfoRspVO;
import com.terminal.mp.service.MpAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 小程序认证 Service 实现类
 */
@Slf4j
@Service
public class MpAuthServiceImpl implements MpAuthService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    public Result<MpLoginRspVO> login(MpLoginReqVO reqVO) {
        // 1. 查询用户
        UserDO user = userMapper.findByUsername(reqVO.getUsername());
        if (user == null) {
            return Result.error(ResultCodeEnum.USERNAME_OR_PWD_ERROR);
        }

        // 2. 校验密码
        if (!passwordEncoder.matches(reqVO.getPassword(), user.getPassword())) {
            return Result.error(ResultCodeEnum.USERNAME_OR_PWD_ERROR);
        }

        // 3. Sa-Token 登录
        StpUtil.login(user.getId());

        // 4. 获取 token
        String token = StpUtil.getTokenValue();

        log.info("小程序用户登录成功: userId={}, username={}", user.getId(), user.getUsername());

        // 5. 返回 token
        return Result.success(MpLoginRspVO.builder()
                .token(token)
                .build());
    }

    @Override
    public Result<MpUserInfoRspVO> getUserInfo() {
        // 1. 获取当前登录用户 ID
        Long userId = StpUtil.getLoginIdAsLong();

        // 2. 查询用户信息
        UserDO user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error(ResultCodeEnum.USERNAME_NOT_FOUND);
        }

        // 3. 返回用户信息（只返回现有字段）
        return Result.success(MpUserInfoRspVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .createTime(user.getCreateTime())
                .build());
    }
}
