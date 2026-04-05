package com.terminal.admin.model.vo.tag;

import com.terminal.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * ClassName: FindTagPageListReqVO
 * Package: com.terminal.weblog.admin.model.vo.tag
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-4 20:39
 * @Version 1.0
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "查询标签分页数据入参 VO")
public class FindTagPageListReqVO extends BasePageQuery {
    /**
     * 标签名称
     */
    private String name;

    /**
     * 创建的起始日�?
     */
    private LocalDate startDate;

    /**
     * 创建的结束日�?
     */
    private LocalDate endDate;

}
