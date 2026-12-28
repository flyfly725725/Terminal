package com.terminal.admin.model.vo.memory;

import com.terminal.common.model.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author smile
 * @create 26-5-26 15:52
 */

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Schema(description = "分页返回参数")
public class FindMemoryPageListRspVO {

    private String id;

    /**
     * 文章标题
     */
    private String title;

    /**
     * 文章内容
     */
    private String content;

    /**
     * 1- 人间碎记 2- 厨神记
     */
    private Integer type;

    /**
     * 记录时间
     */
    private LocalDate recordTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
