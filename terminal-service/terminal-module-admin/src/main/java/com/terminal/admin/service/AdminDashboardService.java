package com.terminal.admin.service;

import com.terminal.common.utils.Result;

/**
 * ClassName: AdminDashboardService
 * Package: com.terminal.weblog.admin.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-26 22:42
 * @Version 1.0
 */
public interface AdminDashboardService {

    /**
     * 获取仪表盘基础统计信息。
     *
     * @return 响应参数工具类
     */
    Result findDashboardStatistics();


    /**
     * 获取仪表盘文章发布热点统计信息。
     *
     * @return 响应参数工具类
     */
    Result findDashboardPublishArticleStatistics();

    /**
     * 获取文章最近一周 PV 访问量统计信息。
     *
     * @return 响应参数工具类
     */
    Result findDashboardPVStatistics();

    /**
     * 获取文章分类统计信息。
     *
     * @return 响应参数工具类
     */
    Result findDashboardCategory();

    /**
     * 获取文章标签统计信息。
     *
     * @return 响应参数工具类
     */
    Result findDashboardTag();
}
