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
 * ClassName: WikiDO
 * Package: com.terminal.common.domain.entity
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-16 10:42
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("t_wiki")
public class WikiDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String cover;

    private String summary;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Boolean isDeleted;

    private Integer weight;

    private Boolean isPublish;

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
