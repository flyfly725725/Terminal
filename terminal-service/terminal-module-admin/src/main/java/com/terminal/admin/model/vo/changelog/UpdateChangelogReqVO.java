package com.terminal.admin.model.vo.changelog;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 编辑更新日志请求，包含目标记录的 ID。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateChangelogReqVO extends AddChangelogReqVO {

    @NotNull(message = "更新日志 ID 不能为空")
    @Positive(message = "更新日志 ID 必须大于 0")
    private Long id;
}
