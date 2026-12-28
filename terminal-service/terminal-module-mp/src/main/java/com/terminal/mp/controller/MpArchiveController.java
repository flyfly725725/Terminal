package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.archive.MpArchiveListReqVO;
import com.terminal.mp.service.MpArchiveService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 小程序归档 Controller
 */
@RestController
@RequestMapping("/mp")
@Tag(name = "小程序-归档接口")
public class MpArchiveController {

    @Resource
    private MpArchiveService mpArchiveService;

    /**
     * 归档列表。
     *
     * @param reqVO 小程序归档列表请求 VO
     * @return 响应参数工具类
     */
    @PostMapping("/archive/list")
    @Operation(summary = "归档列表")
    public Result findArchivePageList(@RequestBody MpArchiveListReqVO reqVO) {
        return mpArchiveService.findArchivePageList(reqVO);
    }
}
