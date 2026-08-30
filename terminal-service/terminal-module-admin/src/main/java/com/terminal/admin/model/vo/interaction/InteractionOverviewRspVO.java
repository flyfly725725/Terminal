package com.terminal.admin.model.vo.interaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 互动数据概览
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InteractionOverviewRspVO {

    private Long commentTotal;
    private Long likeTotal;
    private Long favoriteTotal;
    private Long sevenDayCommentCount;
    private Long sevenDayLikeCount;
    private Long sevenDayFavoriteCount;
}
