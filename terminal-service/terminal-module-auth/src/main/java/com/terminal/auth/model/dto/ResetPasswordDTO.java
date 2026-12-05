package com.terminal.auth.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 忘记密码重置参数。
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ResetPasswordDTO extends BaseDTO {

    private String email;

    private String code;

    private String password;
}
