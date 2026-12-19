package com.terminal.common.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 站点更新日志记录。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_changelog")
public class ChangelogDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String version;
    private String title;
    private String content;
    private String scope;
    private Integer isMilestone;
    private Integer status;
    private LocalDate releaseDate;
    private String createBy;
    private String updateBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted;
}
