package com.terminal.web.model.vo.message;

import lombok.Data;

/**
 * 当前用户分类消息已读请求。
 */
@Data
public class MessageReadAllReqVO {
    private String category = "ALL";
}
