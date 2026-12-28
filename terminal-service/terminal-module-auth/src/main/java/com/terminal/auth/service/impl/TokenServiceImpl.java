package com.terminal.auth.service.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.model.vo.LoginUser;
import com.terminal.auth.service.TokenService;
import com.terminal.common.enums.auth.SessionClientTypeEnum;
import com.terminal.common.utils.IpUtil;
import com.terminal.common.utils.UserAgentParseUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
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
        StpUtil.login(userUuid, new SaLoginParameter().setDeviceType(clientType.name()).setIsShare(false));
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
