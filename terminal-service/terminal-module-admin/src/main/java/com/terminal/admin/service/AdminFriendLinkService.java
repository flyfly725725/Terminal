package com.terminal.admin.service;

import com.terminal.admin.model.vo.FriendLink.*;
import com.terminal.common.utils.Result;

/**
 * ClassName: AdminFriendLinkService
 * Package: com.terminal.admin.service
 * Description:
 *
 * @Author: Smile
 * @Create: 26-4-8 17:50
 */
public interface AdminFriendLinkService {

    /**
     * 添加友链。
     *
     * @param addFriendLinkReqVO 添加友链入参VO
     * @return 响应参数工具类
     */
    Result addLink(AddFriendLinkReqVO addFriendLinkReqVO);

    /**
     * 删除友链。
     *
     * @param deleteFriendLinkReqVO 删除友链入参VO
     * @return 响应参数工具类
     */
    Result delete(DeleteFriendLinkReqVO deleteFriendLinkReqVO);

    /**
     * 友链列表。
     *
     * @param friendLinkPageListReqVO 查询友链分页数据入参 VO
     * @return 响应参数工具类
     */
    Result list(FindFriendLinkPageListReqVO friendLinkPageListReqVO);

    /**
     * 修改友链。
     *
     * @param updateFriendLinkReqVO 更新友链入参VO
     * @return 响应参数工具类
     */
    Result update(UpdateFriendLinkReqVO updateFriendLinkReqVO);

    /**
     * 友链审核。
     *
     * @param auditFriendLinkReqVO 友链审核请求
     * @return 响应参数工具类
     */
    Result audit(AuditFriendLinkReqVO auditFriendLinkReqVO);
}
