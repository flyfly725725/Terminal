package com.terminal.admin.model.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 创作者首页统计结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创作者首页统计结果")
public class FindCreatorStatisticsRspVO {

    private Long articleCount;

    private Long wikiCount;

    private Long memoryCount;

    private Long viewCount;

    private Map<String, Long> publishCalendar;

    private FindDashboardPVStatisticsInfoRspVO pvStatistics;
}
