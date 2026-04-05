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
     * 根据名称查询
     * @param tagName
     * @return
     */
    default TagDO selectByName(String tagName) {
        return selectOne(Wrappers.<TagDO>lambdaQuery().eq(TagDO::getName,tagName).eq(TagDO::getIsDeleted, false));
    }

    /**
     * 根据关键字查�?
     * @param key
     * @return
     */
    default List<TagDO> selectByKey(String key) {
        LambdaQueryWrapper<TagDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(TagDO::getName, key)
                .eq(TagDO::getIsDeleted, false);

        return selectList(wrapper);
    }

    /**
     * 根据标签 ID 批量查询
     * @param tagIds
     * @return
     */
    default List<TagDO> selectByIds(List<Long> tagIds) {
        return selectList(Wrappers.<TagDO>lambdaQuery()
                .in(TagDO::getId, tagIds));
    }

}
