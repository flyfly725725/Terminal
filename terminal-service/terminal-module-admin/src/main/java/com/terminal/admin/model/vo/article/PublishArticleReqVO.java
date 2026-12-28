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
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * 发布文章 VO。
 *
 * @Author : Smile
 * @Create : 25-8-13 21:16
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "发布文章 VO")
public class PublishArticleReqVO {

    @NotBlank(message = "文章标题不能为空")
    @Length(min = 1, max = 40, message = "文章标题字数需大于 1 小于 40")
    private String title;

    @NotBlank(message = "文章内容不能为空")
    private String content;

    private String cover;

    @Size(max = 250, message = "文章摘要字数不能超过 250")
    private String summary;

    @NotNull(message = "文章分类不能为空")
    private Long categoryId;

    @NotEmpty(message = "文章标签不能为空")
    private List<String> tags;

    /**
     * 0: 草稿
     * 1: 发布
     */
    @NotNull(message = "文章状态不能为空")
    private Integer status;

    /**
     * 文章来源：1原创，2转载；旧客户端未传时默认原创。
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
