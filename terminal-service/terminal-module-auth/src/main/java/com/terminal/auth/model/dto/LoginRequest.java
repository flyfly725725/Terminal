package com.terminal.auth.model.dto;

import com.terminal.common.enums.auth.SessionClientTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 用户登录请求。
 *
 * @author smile
 * @create 26-6-30 22:12
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest extends BaseDTO {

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

    /**
     * 由登录入口指定的客户端标识。
     */
    @Builder.Default
    private String clientType = SessionClientTypeEnum.WEB.name();
}
