package com.terminal.web.model.vo.memory;

import com.terminal.common.model.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 查询碎记分页 VO。
 *
 * @author smile
 * @create 26-6-18 00:00
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "查询碎记分页 VO")
public class FindMemoryPageListReqVO extends BasePageQuery {

    /**
     * 类型 1- 人间碎记 2- 厨神记 为空查询所有
     */
    private Integer type;

}
