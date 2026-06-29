package com.terminal.admin.model.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: LoginRspVO
 * Package: com.terminal.weblog.model
 * Description:
 *
 * @Author: Smile
 * @Create: 25-4-20 10:24
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginRspVO {

    /**
     * Token
     */
    private String token;

}
