package com.terminal.admin.model.vo.wiki;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;

/**
 * 新增知识库VO。
 *
 * @Author : Smile
 * @Create : 25-12-16 11:04
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "新增知识库VO")
public class AddWikiReqVO {

    /**
     * 封面
     */
    @NotBlank(message = "封面不能为空")
    private String cover;

    /**
     * 摘要
     */
    @NotBlank(message = "摘要不能为空")
    private String summary;

    /**
     * 标题
     */
    @Length(min = 1, max = 30, message = "标题长度必须在 1-30 个字符之间")
    @NotBlank(message = "标题不能为空")
    private String title;

}
