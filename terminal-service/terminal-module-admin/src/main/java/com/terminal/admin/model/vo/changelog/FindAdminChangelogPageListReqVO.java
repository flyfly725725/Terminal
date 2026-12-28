package com.terminal.admin.model.vo.changelog;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 后台更新日志分页查询。
 */
@Data
public class FindAdminChangelogPageListReqVO {

    @NotNull(message = "当前页不能为空")
    @Min(value = 1, message = "当前页不能小于 1")
    @Max(value = Integer.MAX_VALUE, message = "当前页超出允许范围")
    private Long current = 1L;

    @NotNull(message = "每页数量不能为空")
    @Min(value = 1, message = "每页数量不能小于 1")
    @Max(value = 100, message = "每页数量不能超过 100")
    private Long size = 10L;

    @Size(max = 120, message = "搜索关键词不能超过 120 字符")
    private String keyword;

    @Min(value = 0, message = "发布状态只能为 0 或 1")
    @Max(value = 1, message = "发布状态只能为 0 或 1")
    private Integer status;
}
