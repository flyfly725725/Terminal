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

    Result addLink(AddFriendLinkReqVO addFriendLinkReqVO);

    Result delete(DeleteFriendLinkReqVO deleteFriendLinkReqVO);

    Result list(FindFriendLinkPageListReqVO friendLinkPageListReqVO);

    Result update(UpdateFriendLinkReqVO updateFriendLinkReqVO);

    Result audit(AuditFriendLinkReqVO auditFriendLinkReqVO);
}
