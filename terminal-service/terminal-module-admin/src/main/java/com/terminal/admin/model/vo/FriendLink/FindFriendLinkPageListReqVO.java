package com.terminal.admin.model.vo.FriendLink;/**
 * @author: Smile
 * @create: 26-4-8 21:07
 */

import com.terminal.common.model.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询友链分页数据入参 VO。
 *
 * @author : Smile
 * @create : 26-4-8 21:07
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "查询友链分页数据入参 VO")
public class FindFriendLinkPageListReqVO extends BasePageQuery {

    /**
     * 友链名称
     */
    private String name;

    /**
     * 友链地址
     */
    private String url;

    /**
     * 友链状态
     */
    private Integer status;

}
