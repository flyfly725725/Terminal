package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.wiki.FindWikiArticlePreNextReqVO;
import com.terminal.web.model.vo.wiki.FindWikiArticlePreNextRspVO;
import com.terminal.web.model.vo.wiki.FindWikiCatalogListReqVO;
import com.terminal.web.service.WikiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: WikiController
 * Package: com.terminal.web.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 26-1-20 10:19
 * @Version 1.0
 */
@RestController
@RequestMapping("/wiki")
@Tag(name = "知识库")
public class WikiController {

    @Autowired
    private WikiService wikiService;

    /**
     * 获取知识库列表。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "获取知识库列表")
    @ApiOperationLog(description = "获取知识库列表")
    @RateLimiter(key = "wiki:list", time = 60, count = 60)
    public Result findWikiList() {
        return wikiService.findWikiList();
    }

    /**
     * 获取知识库目录列表。
     *
     * @param findWikiCatalogListReqVO 知识库目录查询请求
     * @return 响应参数工具类
     */
    @PostMapping("/catalog/list")
    @Operation(summary = "获取知识库目录列表")
    @ApiOperationLog(description = "获取知识库目录列表")
    @RateLimiter(key = "wiki:catalog:list", time = 60, count = 60)
    public Result findWikiCatalogList(
            @RequestBody @Validated FindWikiCatalogListReqVO findWikiCatalogListReqVO) {
        return wikiService.findWikiCatalogList(findWikiCatalogListReqVO);
    }

    /**
     * 获取知识库文章上下篇。
     *
     * @param findWikiArticlePreNextReqVO 知识库文章上下篇查询请求
     * @return 响应参数工具类
     */
    @PostMapping("/article/preNext")
    @Operation(summary = "获取知识库文章上下篇")
    @ApiOperationLog(description = "获取知识库文章上下篇")
    @RateLimiter(key = "wiki:article:pre-next", time = 60, count = 60)
    public Result findArticlePreNext(
            @RequestBody @Validated FindWikiArticlePreNextReqVO findWikiArticlePreNextReqVO) {
        return wikiService.findWikiArticlePreNext(findWikiArticlePreNextReqVO);
    }

}
