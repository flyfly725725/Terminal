package com.terminal.web.model.vo.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随机漫步响应 VO。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "随机漫步响应 VO")
public class FindRandomArticleRspVO {

    private Long id;

    private String title;
}
