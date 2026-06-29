package com.terminal.mp.model.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 小程序登录响应 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MpLoginRspVO {

    /**
     * Token（mp- 前缀）
     */
    private String token;
}
