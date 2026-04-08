package com.terminal.web.model.vo.FriendLink;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * ClassName: FindFriendLinkListRspVO
 * Package: com.terminal.web.model.vo.FriendLink
 * Description:
 *
 * @Author: Smile
 * @Create: 26-4-8 15:57
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindFriendLinkListRspVO {

    private Long id;
    /**
     * 名称
     */
    private String name;
    /**
     * 链接
     */
    private String url;
    /**
     *  logo
     */
    private String logo;
    /**
     * 描述
     */
    private String description;
    /**
     * 站长邮箱
     */
    private String email;
    /**
     * 拒绝理由
     */
    private String reason;

    private List <FindFriendLinkListRspVO> friendLinkList;

}
