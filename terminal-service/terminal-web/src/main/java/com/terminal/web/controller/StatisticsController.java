package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.service.StatisticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: StatisticsController
 * Package: com.terminal.weblog.web.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-8 21:14
 * @Version 1.0
 */

@RestController
@RequestMapping("/statistics")
@Tag(name = "统计信息")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取相关统计数据。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/info")
    @Operation(summary = "前台获取统计信息")
    @ApiOperationLog(description = "前台获取统计信息")
    @RateLimiter(key = "statistics:info", time = 60, count = 120)
    public Result findInfo() {
        return statisticsService.findInfo();
    }
}
