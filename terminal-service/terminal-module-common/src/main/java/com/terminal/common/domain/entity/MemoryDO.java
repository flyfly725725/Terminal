package com.terminal.common.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author smile
 * @create 26-5-26 10:09
 *  人间碎记
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_memory")
public class MemoryDO {

    @TableId
    private String id;

    private String title;

    private String content;

    /**
     * 1- 人间碎记 2- 厨神记
     */
    private Integer type;

    private LocalDate recordTime;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /**
     * 作者UUID
     */
    private String authorId;

    /**
     * 创建人UUID
     */
    private String createBy;

    /**
     * 更新人UUID
     */
    private String updateBy;

}
