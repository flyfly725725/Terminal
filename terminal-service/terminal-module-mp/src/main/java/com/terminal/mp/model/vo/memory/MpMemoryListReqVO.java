package com.terminal.mp.model.vo.memory;

import com.terminal.common.model.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 小程序碎记列表请求 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "小程序碎记列表请求 VO")
public class MpMemoryListReqVO extends BasePageQuery {

    /**
     * 类型 1-人间碎记 2-厨神记 为空查询所有
     */
    private Integer type;
}
