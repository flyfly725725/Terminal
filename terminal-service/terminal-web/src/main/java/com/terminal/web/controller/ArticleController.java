package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.article.FindArticleDetailReqVO;
import com.terminal.web.model.vo.article.FindIndexArticlePageListReqVO;
import com.terminal.web.model.vo.article.FindRandomArticleReqVO;
import com.terminal.web.service.ArticleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * ClassName: ArticleController
 * Package: com.terminal.weblog.web.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-17 20:24
 * @Version 1.0
 */

@RestController
@RequestMapping("/article")
@Tag(name = "文章")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 获取首页文章分页数据。
     *
     * @param findIndexArticlePageListReqVO 首页查询文章分页 VO
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "获取首页文章分页数据")
    @ApiOperationLog(description = "获取首页文章分页数据")
    @RateLimiter(key = "article:list", time = 60, count = 20, failOpen = false)
    public Result findArticlePageList(@RequestBody FindIndexArticlePageListReqVO findIndexArticlePageListReqVO) {
        return articleService.findArticlePageList(findIndexArticlePageListReqVO);
    }

    /**
     * 为读者随机抽取一篇公开文章，优先跳过最近浏览的文章。
     *
     * @param reqVO 随机漫步请求 VO，可省略
     * @return 抽中的文章 ID 和标题，无可用文章时数据为空
     */
    @PostMapping("/random")
    @Operation(summary = "随机获取一篇已发布文章")
    @ApiOperationLog(description = "随机获取一篇已发布文章")
    @RateLimiter(key = "article:random", time = 60, count = 30)
    public Result findRandomArticle(@RequestBody(required = false) @Valid FindRandomArticleReqVO reqVO) {
        return articleService.findRandomArticle(reqVO);
    }

    /**
     * 获取文章详情。
     *
     * @param findArticleDetailReqVO 查询文章详情 VO
     * @param request HTTP请求
     * @return 响应参数工具类
     */
    @PostMapping("/detail")
    @Operation(summary = "获取文章详情")
    @ApiOperationLog(description = "获取文章详情")
    @RateLimiter(key = "article:detail", time = 60, count = 60)
    public Result findArticleDetail(@RequestBody FindArticleDetailReqVO findArticleDetailReqVO,
            HttpServletRequest request) {
        return articleService.findArticleDetail(findArticleDetailReqVO, request);
    }

}
