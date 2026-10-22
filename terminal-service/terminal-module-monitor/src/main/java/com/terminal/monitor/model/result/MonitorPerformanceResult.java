package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 性能指标查询结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorPerformanceResult {
    private BigDecimal fcpP75;
    private BigDecimal lcpP75;
    private BigDecimal inpP75;
    private BigDecimal clsP75;
    private BigDecimal ttfbP75;
    private List<MonitorRouteResult> slowRoutes;
}
