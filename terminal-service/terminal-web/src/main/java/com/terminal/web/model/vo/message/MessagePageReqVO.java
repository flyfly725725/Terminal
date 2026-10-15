package com.terminal.web.model.vo.message;

import com.terminal.common.model.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 当前用户消息分页筛选。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MessagePageReqVO extends BasePageQuery {
    private String category = "ALL";
    private Boolean onlyUnread = false;
}
