package com.terminal.web.model.vo.category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: FindCategoryListRspVO
 * Package: com.terminal.weblog.web.model.vo.category
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-17 20:21
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindCategoryListRspVO {

    private Long id;

    private String name;

    private Long count;
}
