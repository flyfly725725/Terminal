package com.terminal.admin.model.vo.wiki;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 新增知识库VO。
 *
 * @Author : Smile
 * @Create : 25-12-16 11:46
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "新增知识库VO")
public class DeleteWikiReqVO {

    @NotNull(message = "id不能为空")
    private Long id;

}
