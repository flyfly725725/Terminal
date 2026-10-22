package com.terminal.web.service;

import com.terminal.common.utils.Result;

/**
 * ClassName: StatisticsService
 * Package: com.terminal.weblog.web.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-8 21:15
 * @Version 1.0
 */
public interface StatisticsService {

    /**
     * 获取统计信息。
     *
     * @return 响应参数工具类
     */
    Result findInfo();
}
