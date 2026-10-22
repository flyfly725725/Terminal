package com.terminal.common.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;
import java.util.Objects;

/**
 * 分页查询响应参数工具类
 * @param <T>
 */
@Data
public class PageResult<T> extends Result<List<T>> {

    /**
     * 总记录数
     */
    private long total = 0L;

    /**
     * 每页显示的记录数，默认每页显示10条
     */
    private long size = 10L;

    /**
     * 当前页码
     */
    private long current;

    /**
     * 总页数
     */
    private long pages;

    /**
     * 将分页信息和记录列表封装为统一的成功分页响应。
     *
     * @param page Mybatis Plus 提供的分页接口
     * @param data 业务数据
     * @param <T> 业务数据类型
     * @return 统一成功分页响应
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


    /**
     * 将分页信息和记录列表封装为统一的成功分页响应。
     *
     * @param total 总记录数
     * @param current 当前页码
     * @param size 每页数量
     * @param data 业务数据
     * @param <T> 业务数据类型
     * @return 统一成功分页响应
     */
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
