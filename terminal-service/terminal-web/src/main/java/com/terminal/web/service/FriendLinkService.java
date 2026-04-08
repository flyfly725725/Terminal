package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.FriendLink.AddFriendLinkReqVO;

/**
 * ClassName: FriendLinkService
 * Package: com.terminal.web.service
 * Description:
 *
 * @Author: Smile
 * @Create: 26-4-8 15:40
 * @Version 1.0
 */
public interface FriendLinkService {

    /**
     * 获取友链列表
     * @return
     */
    Result findFriendLinkList();

    Result addLink(AddFriendLinkReqVO addFriendLinkReqVO);
}
