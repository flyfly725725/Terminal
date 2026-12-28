package com.terminal.web.model.vo.article;

import com.terminal.common.model.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 首页查询文章分页 VO。
 *
 * @Author : Smile
 * @Create : 25-8-17 20:29
 * @Version 1.0
 */

@Data
@Builder
@Schema(description = "首页查询文章分页 VO")
public class FindIndexArticlePageListReqVO extends BasePageQuery {
}
