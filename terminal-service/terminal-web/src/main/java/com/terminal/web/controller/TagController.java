package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.tag.FindTagArticlePageListReqVO;
import com.terminal.web.service.TagService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: TagController
 * Package: com.terminal.weblog.web.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-21 20:27
 * @Version 1.0
 */

@RestController
@RequestMapping("/tag")
@Tag(name = "标签")
public class TagController {

    @Autowired
    private TagService tagService;

    /**
     * 前台获取标签列表。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "前台获取标签列表")
    @ApiOperationLog(description = "前台获取标签列表")
    @RateLimiter(key = "tag:list", time = 60, count = 120)
    public Result findTagList() {
        return tagService.findTagList();
    }

    /**
     * 前台获取标签下文章分页列表。
     *
     * @param findTagArticlePageListReqVO 标签文章分页请求
     * @return 响应参数工具类
     */
    @PostMapping("/article/list")
    @Operation(summary = "前台获取标签下文章分页列表")
    @ApiOperationLog(description = "前台获取标签下文章分页列表")
    @RateLimiter(key = "tag:article:list", time = 60, count = 60)
    public Result findTagPageList(
            @RequestBody @Validated FindTagArticlePageListReqVO findTagArticlePageListReqVO) {
        return tagService.findTagPageList(findTagArticlePageListReqVO);
    }
}
