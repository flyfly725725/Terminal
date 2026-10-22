package com.terminal.mp.service;

import com.terminal.common.utils.Result;

/**
 * 小程序统计 Service 接口
 */
public interface MpStatisticsService {

    /**
     * 获取统计信息。
     *
     * @return 统计信息
     */
    Result findInfo();
}
