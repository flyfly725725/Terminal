package com.terminal.admin.service;

import com.terminal.common.utils.Result;

/**
 * 创作者首页统计服务
 */
public interface CreatorDashboardService {

    /**
     * 统计当前创作者的内容数量、文章浏览量及近一年每日发文量。
     */
    Result findCreatorStatistics();
}
