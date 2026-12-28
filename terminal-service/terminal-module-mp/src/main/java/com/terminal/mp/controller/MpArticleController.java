package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.article.MpArticleDetailReqVO;
import com.terminal.mp.model.vo.article.MpArticleListReqVO;
import com.terminal.mp.service.MpArticleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 小程序文章 Controller
 */
@RestController
@RequestMapping("/mp")
@Tag(name = "小程序-文章接口")
public class MpArticleController {

    @Resource
    private MpArticleService mpArticleService;

    /**
     * 文章列表。
     *
     * @param reqVO 小程序文章列表请求 VO
     * @return 响应参数工具类
     */
    @PostMapping("/article/list")
    @Operation(summary = "文章列表")
    public Result findArticlePageList(@RequestBody MpArticleListReqVO reqVO) {
        return mpArticleService.findArticlePageList(reqVO);
    }

    /**
     * 文章详情。
     *
     * @param reqVO 小程序文章详情请求 VO
     * @return 响应参数工具类
     */
    @PostMapping("/article/detail")
    @Operation(summary = "文章详情")
    public Result findArticleDetail(@RequestBody @Validated MpArticleDetailReqVO reqVO) {
        return mpArticleService.findArticleDetail(reqVO);
    }
}
