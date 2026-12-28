package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.service.CreatorDashboardService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 创作者首页统计接口
 */
@RestController
@RequestMapping("/creator/dashboard")
@Tag(name = "创作者首页统计")
@SaCheckRole("CREATOR")
public class CreatorDashboardController {

    @Resource
    private CreatorDashboardService creatorDashboardService;

    /**
     * 返回当前创作者的内容数量、发文日历和近一周文章 PV。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/statistics")
    @Operation(summary = "创作者首页统计")
    @ApiOperationLog(description = "创作者首页统计")
    public Result findCreatorStatistics() {
        return creatorDashboardService.findCreatorStatistics();
    }
}
