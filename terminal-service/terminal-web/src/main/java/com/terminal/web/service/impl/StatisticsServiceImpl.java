package com.terminal.web.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.CategoryDO;
import com.terminal.common.domain.entity.TagDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.CategoryMapper;
import com.terminal.common.domain.mapper.StatisticsArticlePVMapper;
import com.terminal.common.domain.mapper.TagMapper;
import com.terminal.common.utils.Result;
import com.terminal.web.service.StatisticsService;
import com.terminal.web.model.vo.statistics.FindStatisticsInfoRspVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * ClassName: StatisticsServiceImpl
 * Package: com.terminal.weblog.web.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-8 21:15
 * @Version 1.0
 */
@Service
@Slf4j
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private StatisticsArticlePVMapper articlePVMapper;

    /**
     * 获取统计信息。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findInfo() {

        // 查询文章总数
        Long articleTotalCount = articleMapper.selectCount((Wrappers.<ArticleDO>lambdaQuery().eq(ArticleDO::getIsDeleted, false)));

        // 查询分类总数
        Long categoryTotalCount = categoryMapper.selectCount(Wrappers.<CategoryDO>lambdaQuery().eq(CategoryDO::getIsDeleted, false));

        // 查询标签总数
        Long tagTotalCount = tagMapper.selectCount(Wrappers.<TagDO>lambdaQuery().eq(TagDO::getIsDeleted, false));

        // 总浏览量
        List<ArticleDO> articleDOS = articleMapper.selectAllReadNum();
        Long pvTotalCount = 0L;

        if (!CollectionUtils.isEmpty(articleDOS)) {
            // 所有文章的 read_num 相加
            pvTotalCount = articleDOS.stream().mapToLong(ArticleDO::getReadNum).sum();
        }

        // 组装 VO
        FindStatisticsInfoRspVO vo = FindStatisticsInfoRspVO.builder()
                .articleTotalCount(articleTotalCount)
                .categoryTotalCount(categoryTotalCount)
                .tagTotalCount(tagTotalCount)
                .pvTotalCount(pvTotalCount)
                .build();

        return Result.success(vo);
    }
}
