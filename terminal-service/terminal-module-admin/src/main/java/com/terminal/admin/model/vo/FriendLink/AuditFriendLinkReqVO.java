package com.terminal.admin.model.vo.FriendLink;/**
 * @author: Smile
 * @create: 26-4-9 10:02
 */

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 友链审核请求。
 *
 * @author : Smile
 * @create : 26-4-9 10:02
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuditFriendLinkReqVO {

    @NotNull(message = "友链 ID 不能为空")
    private Long id;

    @NotNull(message = "友链状态不能为空")
    private Integer status;

    private String reason;


}
