package com.terminal.admin.model.vo.changelog;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * 删除更新日志请求。
 */
@Data
public class DeleteChangelogReqVO {

    @NotNull(message = "更新日志 ID 不能为空")
    @Positive(message = "更新日志 ID 必须大于 0")
    private Long id;
}
