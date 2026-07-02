package com.terminal.common.domain.dto;

import com.terminal.common.enums.auth.AuthType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.servlet.http.HttpServletRequest;

/**
 * @author smile
 * @create 26-6-30 22:12
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginRequest {

    private AuthType type;

    /**
     * 邮箱、code等
     */
    private String principal;

    /**
     * 密码
     */
    private String credential;

    /**
     * 请求对象
     */
    private HttpServletRequest request;
}
