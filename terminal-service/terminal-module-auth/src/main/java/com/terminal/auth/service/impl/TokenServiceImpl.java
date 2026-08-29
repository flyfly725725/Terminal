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

    @Override
    public String createToken(LoginUser loginUser) {
        StpUtil.login(loginUser.getUserUuid());

        log.info("用户登录成功: {}", loginUser.getNickname());
        return StpUtil.getTokenValue();
    }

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
