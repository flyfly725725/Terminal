package com.terminal.admin.service;

import com.terminal.admin.model.vo.session.FindOnlineSessionPageListReqVO;
import com.terminal.admin.model.vo.session.FindOnlineSessionRspVO;
import com.terminal.admin.model.vo.session.FindOnlineSessionSummaryRspVO;
import com.terminal.common.utils.PageResult;

import java.util.List;

/**
 * 管理在线设备的查询和下线操作。
 */
public interface OnlineSessionService {

    /**
     * 为管理后台查询满足设备和账号条件的在线会话。
     */
    PageResult<FindOnlineSessionRspVO> findOnlineSessionPageList(FindOnlineSessionPageListReqVO request);

    /**
     * 按登录端统计可用的会话和独立账号。
     */
    FindOnlineSessionSummaryRspVO findOnlineSessionSummary();

    /**
     * 从当前认证账号的设备中查询所有可用会话。
     */
    List<FindOnlineSessionRspVO> findMySessionList();

    /**
     * 管理员从指定账号的设备中下线单个会话。
     */
    void kickoutSession(String userUuid, String sessionKey);

    /**
     * 管理员批量下线指定账号的设备，保留正在操作的会话。
     */
    int kickoutUserSessions(String userUuid);

    /**
     * 下线当前认证账号的某个其他设备。
     */
    void kickoutMySession(String sessionKey);

    /**
     * 下线当前认证账号的其他全部在线设备。
     */
    int kickoutMyOtherSessions();
}
