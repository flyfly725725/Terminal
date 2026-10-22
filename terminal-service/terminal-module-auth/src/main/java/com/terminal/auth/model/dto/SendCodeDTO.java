package com.terminal.auth.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 发送验证码参数。
 *
 * @author smile
 * @create 26-7-7 21:48
 */

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class SendCodeDTO extends BaseDTO {

    private String email;

}
