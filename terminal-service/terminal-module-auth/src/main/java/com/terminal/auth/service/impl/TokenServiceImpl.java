package com.terminal.auth.service.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.strategy.SaStrategy;
import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.model.vo.LoginUser;
import com.terminal.auth.service.TokenService;
import com.terminal.common.enums.auth.SessionClientTypeEnum;
import com.terminal.common.utils.IpUtil;
import com.terminal.common.utils.UserAgentParseUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * @author smile
 * @create 26-7-1 9:49
 */
@Slf4j
@Service
public class TokenServiceImpl implements TokenService {

    private static final DateTimeFormatter LOGIN_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 为已认证的用户创建登录会话并返回认证令牌。
     *
     * @param loginUser 登录用户信息
     * @return 登录认证令牌
     */
    @Override
    public String createToken(LoginUser loginUser) {
        return createToken(loginUser, null);
    }

    /**
     * 签发独立的设备会话，并将登录元数据写入该令牌的会话存储。
     */
    @Override
    public String createToken(LoginUser loginUser, LoginRequest loginRequest) {
        HttpServletRequest request = loginRequest == null ? null : loginRequest.getRequest();
        String userAgent = request == null ? null : request.getHeader("User-Agent");
        SessionClientTypeEnum clientType = loginRequest == null
                ? null : SessionClientTypeEnum.fromCode(loginRequest.getClientType());
        if (clientType == null) {
            clientType = SessionClientTypeEnum.WEB;
        }
        if (clientType == SessionClientTypeEnum.WEB && request != null
                && UserAgentParseUtil.isMiniProgram(userAgent, request.getHeader("Referer"))) {
            clientType = SessionClientTypeEnum.MP;
        }
        String userUuid = loginUser.getUserUuid();
        loginDevice(userUuid, clientType.name());
        String token = StpUtil.getTokenValue();
        boolean miniProgram = clientType == SessionClientTypeEnum.MP;

        SaSession tokenSession = StpUtil.getTokenSession();
        Map<String, Object> metadata = tokenSession.getDataMap();
        metadata.put(CLIENT_TYPE, clientType.name());
        metadata.put(LOGIN_IP, IpUtil.getIpAddressOrUnknown(request));
        metadata.put(BROWSER, UserAgentParseUtil.parseBrowser(userAgent, miniProgram));
        metadata.put(OS, UserAgentParseUtil.parseOs(userAgent, miniProgram));
        metadata.put(LOGIN_TIME, LocalDateTime.now().format(LOGIN_TIME_FORMATTER));
        tokenSession.update();

        log.info("用户登录成功 userUuid={}, clientType={}", userUuid, clientType);
        return token;
    }

    /**
     * 保留认证框架的签发策略，允许相同登录端的每台设备独立下线。
     */
    private void loginDevice(String userUuid, String device) {
        StpLogic logic = StpUtil.getStpLogic();
        if (!logic.getConfigOfIsShare()) {
            StpUtil.login(userUuid, device);
            return;
        }
        SaLoginModel model = new SaLoginModel().setDevice(device).build(logic.getConfigOrGlobal());
        String token = SaStrategy.instance.generateUniqueToken.execute(
                "token", logic.getConfigOfMaxTryTimes(),
                () -> logic.createTokenValue(userUuid, device, model.getTimeoutOrGlobalConfig(), model.getExtraData()),
                value -> logic.getLoginIdNotHandle(value) == null);
        StpUtil.login(userUuid, model.setToken(token));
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
