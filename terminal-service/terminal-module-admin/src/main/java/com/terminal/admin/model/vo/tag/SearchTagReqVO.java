package com.terminal.admin.model.vo.tag;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 模糊查询标签下拉列表数据获取入参VO。
 *
 * @Author : Smile
 * @Create : 25-8-4 21:19
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "模糊查询标签下拉列表数据获取入参VO")
public class SearchTagReqVO {

    /**
     * 标签名称
     */
    private String name;

}
