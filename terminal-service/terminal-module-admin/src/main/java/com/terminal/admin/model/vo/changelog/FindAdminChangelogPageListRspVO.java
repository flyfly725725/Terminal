package com.terminal.admin.model.vo.changelog;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Data;

/**
 * 后台更新日志列表记录。
 */
@Data
@Builder
public class FindAdminChangelogPageListRspVO {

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
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
