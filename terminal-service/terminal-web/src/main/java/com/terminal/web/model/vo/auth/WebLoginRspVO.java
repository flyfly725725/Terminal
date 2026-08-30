package com.terminal.web.model.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 前台登录响应
 */
@Data
@AllArgsConstructor
public class WebLoginRspVO {

    private String token;
}
