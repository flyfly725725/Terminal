package com.terminal.admin.model.vo.session;

import lombok.Builder;
import lombok.Getter;

/**
 * 在线账号和会话的汇总统计。
 */
@Getter
@Builder
public class FindOnlineSessionSummaryRspVO {

    private final long onlineSessionCount;
    private final long onlineUserCount;
    private final long webCount;
    private final long adminCount;
    private final long mpCount;
}
