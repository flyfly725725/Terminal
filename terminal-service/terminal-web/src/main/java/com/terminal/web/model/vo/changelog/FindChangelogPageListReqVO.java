package com.terminal.web.model.vo.changelog;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import lombok.Data;

/**
 * 前台更新日志分页查询。
 */
@Data
public class FindChangelogPageListReqVO {

    @NotNull(message = "当前页不能为空")
    @Min(value = 1, message = "当前页不能小于 1")
    @Max(value = Integer.MAX_VALUE, message = "当前页超出允许范围")
    private Long current = 1L;

    @NotNull(message = "每页数量不能为空")
    @Min(value = 1, message = "每页数量不能小于 1")
    @Max(value = 100, message = "每页数量不能超过 100")
    private Long size = 10L;
}
