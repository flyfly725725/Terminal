package com.terminal.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.terminal.auth.model.vo.LoginUser;
import com.terminal.auth.service.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author smile
 * @create 26-7-1 9:49
 */
@Slf4j
@Service
public class TokenServiceImpl implements TokenService {

    /**
     * 为已认证的用户创建登录会话并返回认证令牌。
     *
     * @param loginUser 登录用户信息
     * @return 登录认证令牌
     */
    @Override
    public String createToken(LoginUser loginUser) {
        StpUtil.login(loginUser.getUserUuid());

        log.info("用户登录成功: {}", loginUser.getNickname());
        return StpUtil.getTokenValue();
    }

    /**
     * 退出当前用户的登录会话，使当前令牌失效。
     */
    @Override
    public void logout() {
        if (!StpUtil.isLogin()) {
            log.info("用户退出登录: 当前会话已失效");
            return;
        }
        StpUtil.logout();
        log.info("用户退出登录成功");
    }
}
