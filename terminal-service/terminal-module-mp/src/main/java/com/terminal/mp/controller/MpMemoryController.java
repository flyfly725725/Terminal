package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.memory.MpMemoryDetailReqVO;
import com.terminal.mp.model.vo.memory.MpMemoryListReqVO;
import com.terminal.mp.service.MpMemoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 小程序碎记 Controller
 */
@RestController
@RequestMapping("/mp")
@Tag(name = "小程序-碎记接口")
public class MpMemoryController {

    @Resource
    private MpMemoryService mpMemoryService;

    /**
     * 碎记列表。
     *
     * @param reqVO 小程序碎记列表请求 VO
     * @return 响应参数工具类
     */
    @PostMapping("/memory/list")
    @Operation(summary = "碎记列表")
    public Result findMemoryPageList(@RequestBody @Validated MpMemoryListReqVO reqVO) {
        return mpMemoryService.findMemoryPageList(reqVO);
    }

    /**
     * 碎记详情。
     *
     * @param reqVO 小程序碎记详情请求 VO
     * @return 响应参数工具类
     */
    @PostMapping("/memory/detail")
    @Operation(summary = "碎记详情")
    public Result findMemoryDetail(@RequestBody @Validated MpMemoryDetailReqVO reqVO) {
        return mpMemoryService.findMemoryDetail(reqVO);
    }
}
