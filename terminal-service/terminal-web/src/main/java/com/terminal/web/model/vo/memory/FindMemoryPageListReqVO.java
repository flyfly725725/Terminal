package com.terminal.web.model.vo.memory;

import com.terminal.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author smile
 * @create 26-6-18 00:00
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "查询碎记分页 VO")
public class FindMemoryPageListReqVO extends BasePageQuery {

    /**
     * 类型 1- 人间碎记 2- 厨神记
     */
    @NotNull(message = "类型不能为空")
    private Integer type;

}
