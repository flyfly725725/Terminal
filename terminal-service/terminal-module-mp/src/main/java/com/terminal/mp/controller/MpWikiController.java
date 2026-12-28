package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.wiki.MpWikiArticlePreNextReqVO;
import com.terminal.mp.model.vo.wiki.MpWikiCatalogListReqVO;
import com.terminal.mp.service.MpWikiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 小程序知识库 Controller
 */
@RestController
@RequestMapping("/mp")
@Tag(name = "小程序-知识库接口")
public class MpWikiController {

    @Resource
    private MpWikiService mpWikiService;

    /**
     * 知识库列表。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/wiki/list")
    @Operation(summary = "知识库列表")
    public Result findWikiList() {
        return mpWikiService.findWikiList();
    }

    /**
     * 知识库目录列表。
     *
     * @param reqVO 小程序知识库目录列表请求 VO
     * @return 响应参数工具类
     */
    @PostMapping("/wiki/catalog/list")
    @Operation(summary = "知识库目录列表")
    public Result findWikiCatalogList(@RequestBody @Validated MpWikiCatalogListReqVO reqVO) {
        return mpWikiService.findWikiCatalogList(reqVO);
    }

    /**
     * 知识库文章上下篇。
     *
     * @param reqVO 小程序知识库文章上下篇请求 VO
     * @return 响应参数工具类
     */
    @PostMapping("/wiki/article/preNext")
    @Operation(summary = "知识库文章上下篇")
    public Result findWikiArticlePreNext(@RequestBody @Validated MpWikiArticlePreNextReqVO reqVO) {
        return mpWikiService.findWikiArticlePreNext(reqVO);
    }
}
