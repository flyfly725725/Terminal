package com.terminal.web.model.vo.interaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 我的互动分页响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FindMyInteractionPageListRspVO {

    private Long id;
    private Long articleId;
    private String articleTitle;
    private String articleCover;
    private String content;
    private LocalDateTime createTime;
}
