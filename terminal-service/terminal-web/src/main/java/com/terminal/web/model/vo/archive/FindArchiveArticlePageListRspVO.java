package com.terminal.web.model.vo.archive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.YearMonth;
import java.util.List;

/**
 * ClassName: FindArchiveArticlePageListRspVO
 * Package: com.terminal.weblog.web.model.vo.archive
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-24 20:06
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindArchiveArticlePageListRspVO {

    /**
     * 归档的月�?
     */
    private YearMonth month;

    private List<FindArchiveArticleRspVO> articles;
}
