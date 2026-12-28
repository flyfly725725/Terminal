package com.terminal.admin.model.vo.changelog;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * 更新日志发布状态变更请求。
 */
@Data
public class UpdateChangelogStatusReqVO {

    @NotNull(message = "更新日志 ID 不能为空")
    @Positive(message = "更新日志 ID 必须大于 0")
    private Long id;

    @NotNull(message = "请选择发布状态")
    @Min(value = 0, message = "发布状态只能为 0 或 1")
    @Max(value = 1, message = "发布状态只能为 0 或 1")
    private Integer status;
}
