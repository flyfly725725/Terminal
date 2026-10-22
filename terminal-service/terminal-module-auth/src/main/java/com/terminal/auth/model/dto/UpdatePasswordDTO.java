package com.terminal.auth.model.dto;

import com.terminal.common.enums.auth.AuthType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 修改密码参数。
 *
 * @author smile
 * @create 26-7-2 19:49
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePasswordDTO extends BaseDTO {

    private AuthType type;

    private String email;

    private String password;

    private String rePassword;
}
