package com.terminal.admin.model.vo.interaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 互动记录分页响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FindInteractionPageListRspVO {

    private Long id;
    private Long articleId;
    private String articleTitle;
    private String userUuid;
    private String nickname;
    private String avatar;
    private String email;
    private LocalDateTime createTime;
}
