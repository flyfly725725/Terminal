package com.terminal.common.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * ClassName: InsertBatchMapper
 * Package: com.terminal.weblog.common.config
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-13 23:17
 * @Version 1.0
 */
public interface InsertBatchMapper<T> extends BaseMapper<T> {

    // 批量插入
    /**
     * 批量插入实体记录，使用自定义 SQL 注入器生成的插入语句。
     *
     * @param batchList 待批量插入的实体列表
     * @return 新增记录数
     */
    int insertBatchSomeColumn(@Param("list") List<T> batchList);
}
