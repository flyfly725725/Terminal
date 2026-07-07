package com.terminal.auth.model.dto;

import com.terminal.common.enums.auth.AuthType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author smile
 * @create 26-7-7 21:49
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class BaseDTO {
    /**
     * 登录方式
     */
    private AuthType type;

}
