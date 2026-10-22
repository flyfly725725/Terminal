package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.memory.MpMemoryDetailReqVO;
import com.terminal.mp.model.vo.memory.MpMemoryListReqVO;
import com.terminal.mp.service.MpMemoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 小程序碎记 Controller
 */
@RestController
@RequestMapping("/mp")
@Api(tags = "小程序-碎记接口")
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
    @ApiOperation("碎记列表")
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
    @ApiOperation("碎记详情")
    public Result findMemoryDetail(@RequestBody @Validated MpMemoryDetailReqVO reqVO) {
        return mpMemoryService.findMemoryDetail(reqVO);
    }
}
