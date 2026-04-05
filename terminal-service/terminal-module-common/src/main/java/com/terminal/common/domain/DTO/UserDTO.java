package com.terminal.common.domain.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * ClassName: UserDTO
 * Package: com.terminal.weblog.common.domain.DTO
 * Description:
 *
 * @Author: Smile
 * @Create: 25-4-22 21:01
 * @Version 1.0
 */
@Data
public class UserDTO {

    @NotNull(message = "用户名不能为空")
    private String name;

    @NotNull(message = "密码不能为空")
    private String password;
}
