package com.terminal.admin.model.vo.session;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * 会话展示信息，对外仅提供脱敏凭证和下线句柄。
 */
@Getter
@Builder
public class FindOnlineSessionRspVO {

    private final String sessionKey;
    private final String tokenMask;
    private final String userUuid;
    private final String username;
    private final String nickname;
    private final String avatar;
    private final String email;
    private final List<String> roles;
    private final String clientType;
    private final String clientTypeName;
    private final String loginIp;
    private final String os;
    private final String browser;
    private final String loginTime;
    private final long timeoutSeconds;
    @JsonProperty("isCurrent")
    private final boolean current;
}
