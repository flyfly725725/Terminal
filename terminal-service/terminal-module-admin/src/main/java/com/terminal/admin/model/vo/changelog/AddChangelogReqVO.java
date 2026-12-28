package com.terminal.admin.model.vo.changelog;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增更新日志请求。
 */
@Data
public class AddChangelogReqVO {

    @NotBlank(message = "版本号不能为空")
    @Size(max = 32, message = "版本号不能超过 32 字符")
    private String version;

    @NotBlank(message = "标题不能为空")
    @Size(max = 120, message = "标题不能超过 120 字符")
    private String title;

    @NotBlank(message = "更新明细不能为空")
    private String content;

    @Size(max = 120, message = "影响范围不能超过 120 字符")
    private String scope;

    @NotNull(message = "里程碑标记不能为空")
    @Min(value = 0, message = "里程碑标记只能为 0 或 1")
    @Max(value = 1, message = "里程碑标记只能为 0 或 1")
    private Integer isMilestone = 0;

    @NotNull(message = "请选择发布状态")
    @Min(value = 0, message = "发布状态只能为 0 或 1")
    @Max(value = 1, message = "发布状态只能为 0 或 1")
    private Integer status = 1;

    @NotNull(message = "发布日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate releaseDate;
}
