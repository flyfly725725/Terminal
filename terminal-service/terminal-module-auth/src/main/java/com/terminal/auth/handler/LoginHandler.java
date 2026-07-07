package com.terminal.auth.handler;

import com.terminal.auth.model.dto.RegisterDTO;
import com.terminal.auth.model.dto.UpdatePasswordDTO;
import com.terminal.auth.model.vo.LoginUser;
import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.common.enums.auth.AuthType;
import com.terminal.common.utils.Result;

/**
 * @author smile
 * @create 26-6-30 22:29
 */
public interface LoginHandler {

    AuthType support();

    LoginUser login(LoginRequest loginInfo);

    Result updatePassword(UpdatePasswordDTO updatePasswordDTO);

    Result register(RegisterDTO registerDto);

    Result sendCode(String email);
}
