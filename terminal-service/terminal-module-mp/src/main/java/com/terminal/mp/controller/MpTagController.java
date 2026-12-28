package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.tag.MpTagArticleListReqVO;
import com.terminal.mp.service.MpTagService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 小程序标签 Controller
 */
@RestController
@RequestMapping("/mp")
@Tag(name = "小程序-标签接口")
public class MpTagController {

    @Resource
    private MpTagService mpTagService;

    /**
     * 标签列表。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/tag/list")
    @Operation(summary = "标签列表")
    public Result findTagList() {
        return mpTagService.findTagList();
    }

    /**
     * 标签下文章列表。
     *
     * @param reqVO 小程序标签文章列表请求 VO
     * @return 响应参数工具类
     */
    @PostMapping("/tag/article/list")
    @Operation(summary = "标签文章列表")
    public Result findTagArticlePageList(@RequestBody @Validated MpTagArticleListReqVO reqVO) {
        return mpTagService.findTagArticlePageList(reqVO);
    }
}
