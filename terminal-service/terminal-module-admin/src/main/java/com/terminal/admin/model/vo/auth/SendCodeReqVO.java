package com.terminal.admin.model.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author smile
 * @create 26-7-7 21:46
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SendCodeReqVO {

    @NotBlank(message = "邮箱不能为空")
    private String email;
}
