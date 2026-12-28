package com.terminal.admin.model.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author smile
 * @create 26-4-24 15:45
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "查询仪表盘标签数量响应VO")
public class FindDashboardTagInfoRspVO {

    private List<String> name;

    private List<Long> count;
}
