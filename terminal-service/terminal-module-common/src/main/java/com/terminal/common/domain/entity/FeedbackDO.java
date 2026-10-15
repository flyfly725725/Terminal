package com.terminal.common.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户反馈实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_feedback")
public class FeedbackDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 提交反馈的用户 UUID
     */
    private String userUuid;

    /**
     * 反馈标题
     */
    private String title;

    /**
     * Markdown 格式的反馈内容
     */
    private String content;

    /**
     * 反馈处理状态
     */
    private Integer status;

    /**
     * 最近处理人 UUID
     */
    private String handleBy;

    /**
     * 最近处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 最近更新人 UUID
     */
    private String updateBy;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记
     */
    private Integer isDeleted;
}
