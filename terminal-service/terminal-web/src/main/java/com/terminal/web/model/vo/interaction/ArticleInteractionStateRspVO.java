package com.terminal.web.model.vo.interaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文章互动状态响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleInteractionStateRspVO {

    private Boolean active;
    private Long count;
}
