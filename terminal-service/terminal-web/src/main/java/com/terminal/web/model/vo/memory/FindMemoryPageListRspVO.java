package com.terminal.web.model.vo.memory;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * @author smile
 * @create 26-6-18 00:00
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "查询碎记分页返回 VO")
public class FindMemoryPageListRspVO {

    private String id;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 类型 1- 人间碎记 2- 厨神记
     */
    private Integer type;

    /**
     * 记录时间
     */
    private LocalDate recordTime;

}
