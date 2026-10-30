package com.terminal.web.model.vo.category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * ClassName: FindCategoryArticlePageListRspVO
 * Package: com.terminal.weblog.web.model.vo.category
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-24 20:48
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindCategoryArticlePageListRspVO {

    private Long id;
    private String cover;
    private String title;

    /**
     * 文章来源：1原创，2转载，空值表示历史未标注。
     */
    private Integer sourceType;

    /**
     * 发布日期
     */
    private LocalDate createDate;

}
