package com.terminal.web.model.vo.tag;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * ClassName: FindTagArticlePageListRspVO
 * Package: com.terminal.weblog.web.model.vo.tag
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-24 22:06
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindTagArticlePageListRspVO {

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
