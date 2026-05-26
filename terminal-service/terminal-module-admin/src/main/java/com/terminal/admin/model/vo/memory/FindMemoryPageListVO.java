package com.terminal.admin.model.vo.memory;

import com.terminal.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author smile
 * @create 26-5-26 15:52
 */

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ApiModel(value = "分页查询")
public class FindMemoryPageListVO extends BasePageQuery {

    /**
     * 标题
     */
    private String title;

    /**
     * 类型 1- 人间碎记 2- 厨神记
     */
    @NotNull(message = "类型不能为空")
    private Integer type;

}
