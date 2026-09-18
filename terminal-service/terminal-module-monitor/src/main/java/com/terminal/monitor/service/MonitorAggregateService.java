package com.terminal.monitor.service;

import java.time.LocalDate;

public interface MonitorAggregateService {
    /**
     * 聚合指定日期的总体指标和页面指标。
     */
    void aggregate(LocalDate statDate);
}
