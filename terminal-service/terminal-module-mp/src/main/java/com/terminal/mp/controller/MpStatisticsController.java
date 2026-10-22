package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.service.MpStatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 小程序统计 Controller
 */
@RestController
@RequestMapping("/mp")
@Api(tags = "小程序-统计接口")
public class MpStatisticsController {

    @Resource
    private MpStatisticsService mpStatisticsService;

    /**
     * 统计信息。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/statistics/info")
    @ApiOperation("统计信息")
    public Result findInfo() {
        return mpStatisticsService.findInfo();
    }
}
