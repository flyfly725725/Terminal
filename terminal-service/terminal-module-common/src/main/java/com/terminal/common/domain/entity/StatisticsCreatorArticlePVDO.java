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
 * 创作者文章每日访问量记录
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_statistics_creator_article_pv")
public class StatisticsCreatorArticlePVDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String authorId;

    private LocalDate pvDate;

    private Long pvCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
