package com.terminal.mp.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.CategoryDO;
import com.terminal.common.domain.entity.TagDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.CategoryMapper;
import com.terminal.common.domain.mapper.StatisticsArticlePVMapper;
import com.terminal.common.domain.mapper.TagMapper;
import com.terminal.common.utils.Result;
import com.terminal.mp.service.MpStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序统计 Service 实现类
 */
@Slf4j
@Service
public class MpStatisticsServiceImpl implements MpStatisticsService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private TagMapper tagMapper;

    @Resource
    private StatisticsArticlePVMapper articlePVMapper;

    /**
     * 获取统计信息。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findInfo() {
        // 查询文章总数
        Long articleCount = articleMapper.selectCount(
                Wrappers.<ArticleDO>lambdaQuery().eq(ArticleDO::getIsDeleted, false)
        );

        // 查询分类总数
        Long categoryCount = categoryMapper.selectCount(
                Wrappers.<CategoryDO>lambdaQuery().eq(CategoryDO::getIsDeleted, false)
        );

        // 查询标签总数
        Long tagCount = tagMapper.selectCount(
                Wrappers.<TagDO>lambdaQuery().eq(TagDO::getIsDeleted, false)
        );

        // 查询总浏览量
        List<ArticleDO> articles = articleMapper.selectAllReadNum();
        Long pvCount = 0L;
        if (articles != null && !articles.isEmpty()) {
            pvCount = articles.stream().mapToLong(ArticleDO::getReadNum).sum();
        }

        // 组装 VO
        Map<String, Object> vo = new HashMap<>();
        vo.put("articleTotalCount", articleCount);
        vo.put("categoryTotalCount", categoryCount);
        vo.put("tagTotalCount", tagCount);
        vo.put("pvTotalCount", pvCount);

        return Result.success(vo);
    }
}
