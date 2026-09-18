package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorRouteResult {
    private String pagePath;
    private String pageTitle;
    private Long pvCount;
    private Long uvCount;
    private Long errorCount;
    private BigDecimal lcpP75;
    private BigDecimal inpP75;
    private BigDecimal clsP75;
}
