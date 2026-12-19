package com.terminal.web.model.vo.article;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.List;

/**
 * 随机漫步请求 VO。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "随机漫步请求 VO")
public class FindRandomArticleReqVO {

    /**
     * 优先排除的文章 ID，首项为当前文章或最近抽中的文章。
     */
    @Size(max = 50, message = "排除文章数量不能超过50条")
    private List<Long> excludeIds;
}
