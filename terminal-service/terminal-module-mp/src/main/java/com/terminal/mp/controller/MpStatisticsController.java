package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.service.MpStatisticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 小程序统计 Controller
 */
@RestController
@RequestMapping("/mp")
@Tag(name = "小程序-统计接口")
public class MpStatisticsController {

    @Resource
    private MpStatisticsService mpStatisticsService;

    /**
     * 统计信息。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/statistics/info")
    @Operation(summary = "统计信息")
    public Result findInfo() {
        return mpStatisticsService.findInfo();
    }
}
