package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.service.AdminDashboardService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: AdminDashboardController
 * Package: com.terminal.weblog.admin.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-26 22:45
 * @Version 1.0
 */

@RestController
@RequestMapping("/admin/dashboard")
@Tag(name = "Admin 仪表盘")
@SaCheckRole("ADMIN")
public class AdminDashboardController {

    @Autowired
    private AdminDashboardService dashboardService;

    /**
     * 获取后台仪表盘基础统计信息。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/statistics")
    @Operation(summary = "获取后台仪表盘基础统计信息")
    @ApiOperationLog(description = "获取后台仪表盘基础统计信息")
    public Result findDashboardStatistics() {
        return dashboardService.findDashboardStatistics();
    }

    /**
     * 获取后台仪表盘文章发布热点统计信息。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/publishArticle/statistics")
    @Operation(summary = "获取后台仪表盘文章发布热点统计信息")
    @ApiOperationLog(description = "获取后台仪表盘文章发布热点统计信息")
    public Result findDashboardPublishArticleStatistics() {
        return dashboardService.findDashboardPublishArticleStatistics();
    }

    /**
     * 获取后台仪表盘最近一月PV 访问量信息。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/pv/statistics")
    @Operation(summary = "获取后台仪表盘最近一月PV 访问量信息")
    @ApiOperationLog(description = "获取后台仪表盘最近一月PV 访问量信息")
    public Result findDashboardPVStatistics() {
        return dashboardService.findDashboardPVStatistics();
    }

    /**
     * 获取后台文章分类及数量。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/category")
    @Operation(summary = "获取后台文章分类及数量")
    @ApiOperationLog(description = "获取后台文章分类及数量")
    public Result findDashboardCategory() {
        return dashboardService.findDashboardCategory();
    }

    /**
     * 获取后台文章标签及数量。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/tag")
    @Operation(summary = "获取后台文章标签及数量")
    @ApiOperationLog(description = "获取后台文章标签及数量")
    public Result findDashboardTag() {
        return dashboardService.findDashboardTag();
    }
}