package com.terminal.web.model.vo.changelog;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Data;

/**
 * 前台已发布的更新日志。
 */
@Data
@Builder
public class FindChangelogPageListRspVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String version;
    private String title;
    private String content;
    private List<String> scopes;
    private Integer isMilestone;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate releaseDate;
    private LocalDateTime createTime;
}
