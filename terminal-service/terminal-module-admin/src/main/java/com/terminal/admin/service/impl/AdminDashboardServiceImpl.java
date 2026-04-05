package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.admin.service.AdminDashboardService;
import com.terminal.common.domain.entity.*;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.terminal.admin.model.vo.dashboard.FindDashboardPVStatisticsInfoRspVO;
import com.terminal.admin.model.vo.dashboard.FindDashboardStatisticsInfoRspVO;
import com.terminal.common.constant.Constants;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.CategoryMapper;
import com.terminal.common.domain.mapper.StatisticsArticlePVMapper;
import com.terminal.common.domain.mapper.TagMapper;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ClassName: AdminDashboardServiceImpl
 * Package: com.terminal.weblog.admin.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-26 22:42
 * @Version 1.0
 */

@Service
@Slf4j
public class AdminDashboardServiceImpl implements AdminDashboardService {

    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private StatisticsArticlePVMapper articlePVMapper;

    /**
     * 获取仪表盘基础统计信息
     *
     * @return
     */
    @Override
    public Result findDashboardStatistics() {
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
            // 所�?read_num 相加
            pvTotalCount = articleDOS.stream().mapToLong(ArticleDO::getReadNum).sum();
        }

        // 组装 VO �?
        FindDashboardStatisticsInfoRspVO vo = FindDashboardStatisticsInfoRspVO.builder()
                .articleTotalCount(articleTotalCount)
                .categoryTotalCount(categoryTotalCount)
                .tagTotalCount(tagTotalCount)
                .pvTotalCount(pvTotalCount)
                .build();

        return Result.success(vo);
    }

    /**
     * 获取文章发布统计信息
     *
     * @return
     */
    @Override
    public Result findDashboardPublishArticleStatistics() {

        //获取当前日期
        LocalDate now = LocalDate.now();

        //获取当前日期前一�?
        LocalDate startDate = now.minusYears(1);

        // 查找这一年内，每日发布的文章数量
        List<ArticlePublishCountDO> articlePublishCountDOS = articleMapper.selectDateArticlePublishCount(startDate, now.plusDays(1));

        Map<LocalDate, Long> map = null;

        if (!CollectionUtils.isEmpty(articlePublishCountDOS)) {
            // DO �?Map
            Map<LocalDate, Long> dateArticleCountMap = articlePublishCountDOS.stream()
                    .collect(Collectors.toMap(ArticlePublishCountDO::getDate, ArticlePublishCountDO::getCount));

            // 有序 Map, 返回的日期文章数需要以升序排列
            map = Maps.newLinkedHashMap();
            // 从上一年的今天循环到今�?
            for (; startDate.isBefore(now) || startDate.isEqual(now); startDate = startDate.plusDays(1)) {
                // 以日期作�?key �?dateArticleCountMap 中取文章发布总量
                Long count = dateArticleCountMap.get(startDate);
                // 设置到返�?Map
                map.put(startDate, Objects.isNull(count) ? 0 : count);
            }
        }
        return Result.success(map);
    }

    /**
     * 获取文章最近一�?PV 访问量统计信�?
     *
     * @return
     */
    @Override
    public Result findDashboardPVStatistics() {
        // 查询最近一周的 PV 访问量记�?
        List<StatisticsArticlePVDO> articlePVDOS = articlePVMapper.selectLatestWeekRecords();

        Map<LocalDate, Long> pvDateCountMap = Maps.newHashMap();
        if (!CollectionUtils.isEmpty(articlePVDOS)) {
            // �?Map, 方便后续通过日期获取 PV 访问�?
            pvDateCountMap = articlePVDOS.stream()
                    .collect(Collectors.toMap(StatisticsArticlePVDO::getPvDate, StatisticsArticlePVDO::getPvCount));
        }

        FindDashboardPVStatisticsInfoRspVO vo = null;

        // 日期集合
        List<String> pvDates = Lists.newArrayList();
        // PV 集合
        List<Long> pvCounts = Lists.newArrayList();

        // 当前日期
        LocalDate currDate = LocalDate.now();
        // 一周前
        LocalDate tmpDate = currDate.minusWeeks(1);
        // 从一周前开始循�?
        for (; tmpDate.isBefore(currDate) || tmpDate.isEqual(currDate); tmpDate = tmpDate.plusDays(1)) {
            // 设置对应日期�?PV 访问�?
            pvDates.add(tmpDate.format(Constants.MONTH_DAY_FORMATTER));
            Long pvCount = pvDateCountMap.get(tmpDate);
            pvCounts.add(Objects.isNull(pvCount) ? 0 : pvCount);
        }

        vo = FindDashboardPVStatisticsInfoRspVO.builder()
                .pvDates(pvDates)
                .pvCounts(pvCounts)
                .build();

        return Result.success(vo);
    }
}
