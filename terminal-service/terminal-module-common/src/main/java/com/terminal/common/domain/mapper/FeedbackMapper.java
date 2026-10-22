package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.FeedbackDO;
import com.terminal.common.enums.ConstantEnum;

import java.util.Objects;

/**
 * 用户反馈数据访问层
 */
public interface FeedbackMapper extends BaseMapper<FeedbackDO> {

    /**
     * 锁定未删除反馈，统一串行化删除与状态处理。
     *
     * @param id 反馈ID
     * @return 用户反馈实体
     */
    default FeedbackDO selectNotDeletedForUpdate(Long id) {
        return selectOne(Wrappers.<FeedbackDO>lambdaQuery()
                .eq(FeedbackDO::getId, id)
                .eq(FeedbackDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode())
                .last("FOR UPDATE"));
    }

    /**
     * 查询未删除反馈分页数据。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @param title 标题关键词
     * @param status 处理状态
     * @return 反馈分页数据
     */
    default Page<FeedbackDO> selectPageList(Long current, Long size, String title, Integer status) {
        Page<FeedbackDO> page = new Page<>(current, size);
        LambdaQueryWrapper<FeedbackDO> wrapper = Wrappers.<FeedbackDO>lambdaQuery()
                .eq(FeedbackDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode())
                .like(StringUtils.isNotBlank(title), FeedbackDO::getTitle, title)
                .eq(Objects.nonNull(status), FeedbackDO::getStatus, status)
                .orderByDesc(FeedbackDO::getCreateTime);
        return selectPage(page, wrapper);
    }

    /**
     * 查询未删除反馈详情。
     *
     * @param id 记录ID
     * @return 反馈实体
     */
    default FeedbackDO selectNotDeletedById(Long id) {
        return selectOne(Wrappers.<FeedbackDO>lambdaQuery()
                .eq(FeedbackDO::getId, id)
                .eq(FeedbackDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode()));
    }

    /**
     * 查询指定状态的未删除反馈数量。
     *
     * @param status 处理状态
     * @return 反馈数量
     */
    default Long selectStatusCount(Integer status) {
        return selectCount(Wrappers.<FeedbackDO>lambdaQuery()
                .eq(FeedbackDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode())
                .eq(FeedbackDO::getStatus, status));
    }
}
