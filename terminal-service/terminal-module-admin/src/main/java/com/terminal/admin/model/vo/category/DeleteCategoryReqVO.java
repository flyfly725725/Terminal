package com.terminal.admin.model.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 删除分类入参VO。
 *
 * @Author : Smile
 * @Create : 25-7-21 21:24
 * @Version 1.0
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "删除分类入参VO")
public class DeleteCategoryReqVO {

    @NotNull(message = "分类id不能为空")
    private Long id;

}
