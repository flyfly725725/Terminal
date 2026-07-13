package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.WikiDO;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * ClassName: WikiMapper
 * Package: com.terminal.common.domain.mapper
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-16 10:51
 * @Version 1.0
 */
public interface WikiMapper extends BaseMapper<WikiDO> {

    /**
     * 分页查询
     *
     * @param current
     * @param size
     * @param title
     * @param startDate
     * @param endDate
     * @param isPublish
     * @return
     */
    default Page<WikiDO> selectPageList(Long current, Long size, String title, LocalDate startDate, LocalDate endDate, Boolean isPublish) {
        return selectPageList(current, size, title, startDate, endDate, isPublish, null);
    }

    /**
     * 分页查询（支持按作者过滤）
     *
     * @param current
     * @param size
     * @param title
     * @param startDate
     * @param endDate
     * @param isPublish
     * @param authorId
     * @return
     */
    default Page<WikiDO> selectPageList(Long current, Long size, String title, LocalDate startDate, LocalDate endDate, Boolean isPublish, String authorId) {
        // 分页对象(查询第几页、每页多少条)
        Page<WikiDO> page = new Page<>(current, size);

        // 构建查询条件
        LambdaQueryWrapper<WikiDO> wrapper = Wrappers.<WikiDO>lambdaQuery()
                .eq(StringUtils.isNotBlank(authorId), WikiDO::getAuthorId, authorId) // 按作者过滤
                .like(StringUtils.isNotBlank(title), WikiDO::getTitle, title) // like 模块查询
                .ge(Objects.nonNull(startDate), WikiDO::getCreateTime, startDate) // 大于等于 startDate
                .le(Objects.nonNull(endDate), WikiDO::getCreateTime, endDate)  // 小于等于 endDate
                .eq(Objects.nonNull(isPublish), WikiDO::getIsPublish, isPublish) // 发布状态
                .eq(WikiDO::getIsDeleted, false)
                .orderByDesc(WikiDO::getWeight) // 按权重倒序
                .orderByDesc(WikiDO::getCreateTime); // 按创建时间倒叙

        return selectPage(page, wrapper);
    }

    /**
     * 查询最大权重
     *
     * @return
     */
    default WikiDO selectMaxWeight(){
        return selectOne(Wrappers.<WikiDO>lambdaQuery()
                .orderByDesc(WikiDO::getWeight)
                .last("LIMIT 1"));
    }

    /**
     * 查询已发布的知识
     * @return
     */
    default List<WikiDO> selectPublished(){
        return selectList(Wrappers.<WikiDO>lambdaQuery()
                .eq(WikiDO::getIsPublish, 1)
                .eq(WikiDO::getIsDeleted, false)
                .orderByDesc(WikiDO::getWeight)
                .orderByDesc(WikiDO::getCreateTime)
                );
    }

}
