package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.terminal.common.domain.entity.CategoryDO;

import java.util.List;

/**
 * ClassName: CategoryMapper
 * Package: com.terminal.weblog.common.domain.mapper
 * Description:
 *
 * @Author: Smile
 * @Create: 25-7-19 23:40
 * @Version 1.0
 */
public interface CategoryMapper extends BaseMapper<CategoryDO> {

    /**
     * 按分类名称读取分类，供分类重名校验使用。
     *
     * @param categoryName 分类名称
     * @return 按分类名称读取分类
     */
    default CategoryDO selectByName(String categoryName) {
        // 构建查询条件
        LambdaQueryWrapper<CategoryDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CategoryDO::getName, categoryName)
                .eq(CategoryDO::getIsDeleted, false);

        // 执行查询
        return selectOne(wrapper);
    }

    /**
     * 读取未删除分类，供分类选项和列表展示。
     *
     * @return 未删除分类集合
     */
    default List<CategoryDO> selectAll() {
        LambdaQueryWrapper<CategoryDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CategoryDO::getIsDeleted, false);

        return selectList(wrapper);
    }
}
