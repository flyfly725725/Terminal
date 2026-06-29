package com.terminal.mp.model.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 小程序用户信息响应 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MpUserInfoRspVO {

    /**
     * 用户 ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 注册时间
     */
    private LocalDateTime createTime;
}
