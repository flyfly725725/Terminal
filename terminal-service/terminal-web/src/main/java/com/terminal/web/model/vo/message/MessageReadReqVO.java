package com.terminal.web.model.vo.message;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 单条消息已读请求。
 */
@Data
public class MessageReadReqVO {
    @NotNull(message = "消息不能为空")
    private Long id;
}
