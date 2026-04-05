package com.terminal.common.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;
import java.util.Objects;

/**
 * 分页查询响应�?
 * @param <T>
 */
@Data
public class PageResult<T> extends Result<List<T>> {

    /**
     * 总记录数
     */
    private long total = 0L;

    /**
     * 每页显示的记录数，默认每页显�?10 �?
     */
    private long size = 10L;

    /**
     * 当前页码
     */
    private long current;

    /**
     * 总页�?
     */
    private long pages;

    /**
     * 成功响应
     * @param page Mybatis Plus 提供的分页接�?
     * @param data
     * @return
     * @param <T>
     */
    public static <T> PageResult<T> success(IPage page, List<T> data) {
        PageResult<T> response = new PageResult<>();
        response.setSuccess(true);
        response.setCurrent(Objects.isNull(page) ? 1L : page.getCurrent());
        response.setSize(Objects.isNull(page) ? 10L : page.getSize());
        response.setPages(Objects.isNull(page) ? 0L : page.getPages());
        response.setTotal(Objects.isNull(page) ? 0L : page.getTotal());
        response.setData(data);
        return response;
    }


    public static <T> PageResult<T> success(long total, long current, long size, List<T> data) {
        PageResult<T> response = new PageResult<>();
        response.setSuccess(true);
        response.setCurrent(current);
        response.setSize(size);
        // 计算总页�?
        int pages = (int) Math.ceil((double) total / size);
        response.setPages(pages);
        response.setTotal(total);
        response.setData(data);
        return response;
    }

}
