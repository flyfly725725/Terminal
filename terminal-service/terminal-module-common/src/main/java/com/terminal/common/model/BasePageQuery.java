package com.terminal.common.model;

import lombok.Data;

/**
 * 基础分页查询参数
 */
@Data
public class BasePageQuery {

    /**
     * 当前页码, 默认第一�?
     */
    private Long current = 1L;
    /**
     * 每页展示的数据数量，默认每页展示 10 条数�?
     */
    private Long size = 10L;

}
