package com.terminal.auth.handler;

import com.terminal.auth.model.LoginUser;
import com.terminal.common.domain.dto.LoginRequest;
import com.terminal.common.enums.auth.AuthType;

/**
 * @author smile
 * @create 26-6-30 22:29
 */
public interface LoginHandler {

    AuthType support();

    LoginUser login(LoginRequest loginInfo);
}
