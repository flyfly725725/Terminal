package com.terminal.admin.model.vo.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 更新文章请求参数。
 *
 * @Author : Smile
 * @Create : 25-8-17 11:18
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "更新文章请求参数")
public class UpdateArticleReqVO {

    @NotNull(message = "文章 ID 不能为空")
    private Long id;

    @NotBlank(message = "文章标题不能为空")
    @Length(min = 1, max = 40, message = "文章标题字数需大于 1 小于 40")
    private String title;

    @NotBlank(message = "文章内容不能为空")
    private String content;

    private String cover;

    private String summary;

    @NotNull(message = "文章分类不能为空")
    private Long categoryId;

    @NotEmpty(message = "文章标签不能为空")
    private List<String> tags;

    @NotNull(message = "文章状态不能为空")
    private Integer status;

    /**
     * 文章来源：1原创，2转载；旧客户端未传时保留原有来源信息。
     */
    @Min(value = 1, message = "文章来源类型只能为原创或转载")
    @Max(value = 2, message = "文章来源类型只能为原创或转载")
    private Integer sourceType;

    /**
     * 转载原文链接，发布转载文章时必填。
     */
    @Size(max = 2048, message = "原文链接不能超过2048个字符")
    private String sourceUrl;

}
