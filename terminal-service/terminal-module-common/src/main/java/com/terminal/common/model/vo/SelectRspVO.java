package com.terminal.common.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Select 下拉列表数据出参VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SelectRspVO {
    /**
     * Select 下拉列表的展示文本
     */
    private String label;

    /**
     * Select 下拉列表的值
     */
    private Object value;
}
