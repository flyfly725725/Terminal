package com.terminal.auth.model.dto;

import com.terminal.common.enums.auth.AuthType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author smile
 * @create 26-7-2 19:49
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdatePasswordDTO {

    private AuthType type;

    private String email;

    private String password;

    private String rePassword;
}
