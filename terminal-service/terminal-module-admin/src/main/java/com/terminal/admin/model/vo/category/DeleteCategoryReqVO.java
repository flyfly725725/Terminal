package com.terminal.admin.model.vo.category;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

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
@ApiModel(value = "删除分类入参VO")
public class DeleteCategoryReqVO {

    @NotNull(message = "分类id不能为空")
    private Long id;

}
