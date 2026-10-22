package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.MemoryDO;
import com.terminal.common.enums.ConstantEnum;

import java.util.Objects;

/**
 * ClassName: MemoryMapper
 */

public interface MemoryMapper extends BaseMapper<MemoryDO> {

    /**
     * 按标题、类型和可选作者范围查询未删除碎记的分页数据。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @param title 标题
     * @param type 类型编码
     * @return 按标题、类型和可选作者范围查询未删除碎记的分页数据
     */
    default Page<MemoryDO> selectPageList(Long current, Long size, String title, Integer type) {
        return selectPageList(current, size, title, type, null);
    }

    /**
     * 按标题、类型和可选作者范围查询未删除碎记的分页数据。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @param title 标题
     * @param type 类型编码
     * @param authorId 作者UUID
     * @return 按标题、类型和可选作者范围查询未删除碎记的分页数据
     */
    default Page<MemoryDO> selectPageList(Long current, Long size, String title, Integer type, String authorId) {
        Page<MemoryDO> page = new Page<>(current, size);

        LambdaQueryWrapper<MemoryDO> wrapper = Wrappers.<MemoryDO>lambdaQuery()
                .eq(MemoryDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode())
                .eq(StringUtils.isNotBlank(authorId), MemoryDO::getAuthorId, authorId)
                .like(StringUtils.isNotBlank(title), MemoryDO::getTitle, title)
                .eq(Objects.nonNull(type), MemoryDO::getType, type)
                .orderByDesc(MemoryDO::getRecordTime)
                .orderByDesc(MemoryDO::getCreateTime);

        return selectPage(page, wrapper);
    }

    /**
     * 按碎记ID读取未删除记录，供详情和编辑校验使用。
     *
     * @param id 记录ID
     * @return 按碎记ID读取未删除记录
     */
    default MemoryDO selectNotDeletedById(String id) {
        return selectOne(Wrappers.<MemoryDO>lambdaQuery()
                .eq(MemoryDO::getId, id)
                .eq(MemoryDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode()));
    }

}
