package com.terminal.admin.model.vo.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * ClassName: UpdateArticleIsTopReqVO
 * Package: com.terminal.admin.model.vo.article
 * Description:
 * 文章置顶VO
 * @Author: Smile
 * @Create: 25-12-5 10:17
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "文章置顶更新请求VO")
public class UpdateArticleIsTopReqVO {

    @NotNull(message = "文章ID不能为空")
    private Long id;

    @NotNull(message = "文章置顶状态不能为空")
    private Boolean isTop;

}
