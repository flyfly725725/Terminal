package com.terminal.auth.model.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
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
