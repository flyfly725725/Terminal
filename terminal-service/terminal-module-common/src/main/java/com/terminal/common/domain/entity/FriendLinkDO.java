package com.terminal.common.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ClassName: FriendLinkDO
 * Package: com.terminal.common.domain.entity
 * Description:
 * 友链
 * @Author: Smile
 * @Create: 26-4-8 15:19
 * @Version 1.0
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_friend_link")
public class FriendLinkDO {

    @TableId(type = IdType.AUTO)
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
     * 状态 0:待审核 1:审核通过 2:审核未通过
     */
    private Integer status;

    /**
     * 拒绝理由
     */
    private String reason;

    private Boolean isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
