package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.search.SearchArticlePageListReqVO;
import com.terminal.web.service.SearchService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: SearchController
 * Package: com.terminal.web.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-15 21:59
 * @Version 1.0
 */


@RestController
@Tag(name = "搜索")
public class SearchController {

    @Autowired
    private SearchService searchService;

    /**
     * 文章搜索。
     *
     * @param searchArticlePageListReqVO 文章搜索 VO
     * @return 响应参数工具类
     */
    @PostMapping("/article/search")
    @Operation(summary = "文章搜索")
    @ApiOperationLog(description = "文章搜索")
    @RateLimiter(key = "article:search", time = 60, count = 30)
    public Result searchArticlePageList(@RequestBody @Validated SearchArticlePageListReqVO searchArticlePageListReqVO) {
        return searchService.searchArticlePageList(searchArticlePageListReqVO);
    }
}
