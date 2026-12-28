package com.terminal.auth.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 用户注册参数。
 *
 * @author smile
 * @create 26-7-7 21:29
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterDTO extends BaseDTO {

    private String email;

    private String code;

    private String password;

    /**
     * 请求对象
     */
    private HttpServletRequest request;

}
