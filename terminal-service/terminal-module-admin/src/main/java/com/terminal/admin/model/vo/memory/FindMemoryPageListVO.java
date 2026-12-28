package com.terminal.admin.model.vo.memory;

import com.terminal.common.model.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 分页查询。
 *
 * @author smile
 * @create 26-5-26 15:52
 */

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Schema(description = "分页查询")
public class FindMemoryPageListVO extends BasePageQuery {

    /**
     * 标题
     */
    private String title;

    /**
     * 类型 1- 人间碎记 2- 厨神记 不传则默认查所有
     */
    private Integer type;

}
