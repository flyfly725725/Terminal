package com.terminal.web.model.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 前台用户信息响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebUserInfoRspVO {

    private String uuid;
    private String nickname;
    private String email;
    private String avatar;
    private List<String> roles;
}
