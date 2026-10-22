package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.terminal.admin.model.vo.dashboard.FindDashboardCategoryInfoRspVO;
import com.terminal.admin.model.vo.dashboard.FindDashboardPVStatisticsInfoRspVO;
import com.terminal.admin.model.vo.dashboard.FindDashboardStatisticsInfoRspVO;
import com.terminal.admin.model.vo.dashboard.FindDashboardTagInfoRspVO;
import com.terminal.admin.service.AdminDashboardService;
import com.terminal.common.constant.Constants;
import com.terminal.common.domain.entity.*;
import com.terminal.common.domain.mapper.*;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.*;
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
    @Autowired
    private ArticleCategoryRelMapper articleCategoryRelMapper;
    @Autowired
    private ArticleTagRelMapper articleTagRelMapper;

    /**
     * 获取仪表盘基础统计信息。
     *
     * @return 响应参数工具类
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
            // 所有文章的 readNum 相加
            pvTotalCount = articleDOS.stream().mapToLong(ArticleDO::getReadNum).sum();
        }

        // 组装 VO
        FindDashboardStatisticsInfoRspVO vo = FindDashboardStatisticsInfoRspVO.builder()
                .articleTotalCount(articleTotalCount)
                .categoryTotalCount(categoryTotalCount)
                .tagTotalCount(tagTotalCount)
                .pvTotalCount(pvTotalCount)
                .build();

        return Result.success(vo);
    }

    /**
     * 获取文章发布统计信息。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findDashboardPublishArticleStatistics() {

        //获取当前日期
        LocalDate now = LocalDate.now();

        //获取当前日期前一年
        LocalDate startDate = now.minusYears(1);

        // 查找这一年内，每日发布的文章数量
        List<ArticlePublishCountDO> articlePublishCountDOS = articleMapper.selectDateArticlePublishCount(startDate, now.plusDays(1));

        Map<LocalDate, Long> map = null;

        if (!CollectionUtils.isEmpty(articlePublishCountDOS)) {
            // DO 转换为 Map
            Map<LocalDate, Long> dateArticleCountMap = articlePublishCountDOS.stream()
                    .collect(Collectors.toMap(ArticlePublishCountDO::getDate, ArticlePublishCountDO::getCount));

            // 有序 Map, 返回的日期文章数需要以升序排列
            map = Maps.newLinkedHashMap();
            // 从上一年的今天循环到今天
            for (; startDate.isBefore(now) || startDate.isEqual(now); startDate = startDate.plusDays(1)) {
                // 以日期作为 key 取文章发布总量
                Long count = dateArticleCountMap.get(startDate);
                // 设置到返回 Map
                map.put(startDate, Objects.isNull(count) ? 0 : count);
            }
        }
        return Result.success(map);
    }

    /**
     * 获取文章最近一周 PV 访问量统计信息。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findDashboardPVStatistics() {
        // 查询最近一周的 PV 访问量记录
        List<StatisticsArticlePVDO> articlePVDOS = articlePVMapper.selectLatestWeekRecords();

        Map<LocalDate, Long> pvDateCountMap = Maps.newHashMap();
        if (!CollectionUtils.isEmpty(articlePVDOS)) {
            // DO 转换为 Map 访问量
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
        // 从一周前开始循环到当前日期
        for (; tmpDate.isBefore(currDate) || tmpDate.isEqual(currDate); tmpDate = tmpDate.plusDays(1)) {
            // 设置对应日期的 PV 访问量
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

    /**
     * 获取文章分类统计信息。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findDashboardCategory() {
        //查询所有分类
        List<CategoryDO> categoryDOS = categoryMapper.selectAll();
        //查询分类文章关联表数据
        List<ArticleCategoryRelDO> articleCategoryRelDOS = articleCategoryRelMapper.selectList(null);

        List<FindDashboardCategoryInfoRspVO> vos = new ArrayList<>();

        categoryDOS.forEach(category -> {
            long count = articleCategoryRelDOS.stream().filter(relDO -> relDO.getCategoryId().equals(category.getId())).count();

            vos.add(FindDashboardCategoryInfoRspVO.builder()
                    .name(category.getName())
                    .value(count).build());

        });

        return Result.success(vos);
    }

    /**
     * 获取文章标签统计信息。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findDashboardTag() {
        //获取标签数据
        List<TagDO> tagList = tagMapper.selectList(new LambdaQueryWrapper<TagDO>().eq(TagDO::getIsDeleted, false));

        //查询标签文章关联表数据
        List<ArticleTagRelDO> tagRelList = articleTagRelMapper.selectList(null);

        HashMap<String, Long> map = new HashMap<>();
        tagList.forEach(tag -> {
            long count = tagRelList.stream().filter(relDO -> relDO.getTagId().equals(tag.getId())).count();
            map.put(tag.getName(), count);
        });

        List<Map.Entry<String, Long>> collect = map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .toList();

        List<String> names = collect.stream()
                .map(Map.Entry::getKey)
                .toList();

        List<Long> counts = collect.stream()
                .map(Map.Entry::getValue)
                .toList();

        FindDashboardTagInfoRspVO vo = FindDashboardTagInfoRspVO.builder()
                .name(names)
                .count(counts)
                .build();

        //只取前五
        vo.setName(vo.getName().subList(0, Math.min(vo.getName().size(), 5)));
        return Result.success(vo);
    }
}
