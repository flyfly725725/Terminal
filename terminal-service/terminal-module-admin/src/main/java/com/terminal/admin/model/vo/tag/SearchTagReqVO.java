package com.terminal.admin.model.vo.tag;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: SearchTagReqVO
 * Package: com.terminal.weblog.admin.model.vo.tag
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-4 21:19
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "模糊查询标签下拉列表数据获取入参VO")
public class SearchTagReqVO {

    /**
     * 标签�?
     */
    private String name;

}
