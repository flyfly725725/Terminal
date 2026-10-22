package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.article.FindArticleDetailReqVO;
import com.terminal.web.model.vo.article.FindIndexArticlePageListReqVO;
import com.terminal.web.service.ArticleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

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
@Api(tags = "文章")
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
    @ApiOperation(value = "获取首页文章分页数据")
    @ApiOperationLog(description = "获取首页文章分页数据")
    @RateLimiter(key = "article:list", time = 60, count = 20, failOpen = false)
    public Result findArticlePageList(@RequestBody FindIndexArticlePageListReqVO findIndexArticlePageListReqVO) {
        return articleService.findArticlePageList(findIndexArticlePageListReqVO);
    }

    /**
     * 获取文章详情。
     *
     * @param findArticleDetailReqVO 查询文章详情 VO
     * @param request HTTP请求
     * @return 响应参数工具类
     */
    @PostMapping("/detail")
    @ApiOperation(value = "获取文章详情")
    @ApiOperationLog(description = "获取文章详情")
    @RateLimiter(key = "article:detail", time = 60, count = 60)
    public Result findArticleDetail(@RequestBody FindArticleDetailReqVO findArticleDetailReqVO,
            HttpServletRequest request) {
        return articleService.findArticleDetail(findArticleDetailReqVO, request);
    }

}
