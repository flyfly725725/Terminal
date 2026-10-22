package com.terminal.auth.model.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 登录用户信息。
 *
 * @author smile
 * @create 26-6-30 22:19
 */
@Data
@Builder
public class LoginUser {

    private String userUuid;

    private String nickname;

    private List<String> roles;
}
