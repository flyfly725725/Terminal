package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.TagDO;

import java.util.List;

/**
 * 标签Mapper
 *
 * @author Fly
 */
public interface TagMapper extends BaseMapper<TagDO> {

    /**
     * 根据名称查询。
     *
     * @param tagName 标签名称
     * @return 标签实体类
     */
    default TagDO selectByName(String tagName) {
        return selectOne(Wrappers.<TagDO>lambdaQuery().eq(TagDO::getName,tagName).eq(TagDO::getIsDeleted, false));
    }

    /**
     * 根据关键字查询。
     *
     * @param key 键
     * @return 标签实体类列表
     */
    default List<TagDO> selectByKey(String key) {
        LambdaQueryWrapper<TagDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(TagDO::getName, key)
                .eq(TagDO::getIsDeleted, false);

        return selectList(wrapper);
    }

    /**
     * 根据标签 ID 批量查询。
     *
     * @param tagIds 标签ID列表
     * @return 标签实体类列表
     */
    default List<TagDO> selectByIds(List<Long> tagIds) {
        return selectList(Wrappers.<TagDO>lambdaQuery()
                .in(TagDO::getId, tagIds));
    }

}
