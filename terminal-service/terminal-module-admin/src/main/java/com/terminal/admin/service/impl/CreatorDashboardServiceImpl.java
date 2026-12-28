package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.admin.model.vo.dashboard.FindCreatorStatisticsRspVO;
import com.terminal.admin.model.vo.dashboard.FindDashboardPVStatisticsInfoRspVO;
import com.terminal.admin.service.CreatorDashboardService;
import com.terminal.admin.utils.PermissionUtil;
import com.terminal.common.constant.Constants;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.ArticlePublishCountDO;
import com.terminal.common.domain.entity.MemoryDO;
import com.terminal.common.domain.entity.StatisticsCreatorArticlePVDO;
import com.terminal.common.domain.entity.WikiDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.MemoryMapper;
import com.terminal.common.domain.mapper.StatisticsCreatorArticlePVMapper;
import com.terminal.common.domain.mapper.WikiMapper;
import com.terminal.common.enums.ConstantEnum;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.common.utils.Result;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 创作者首页统计服务实现
 */
@Service
public class CreatorDashboardServiceImpl implements CreatorDashboardService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private WikiMapper wikiMapper;

    @Resource
    private MemoryMapper memoryMapper;

    @Resource
    private StatisticsCreatorArticlePVMapper creatorArticlePVMapper;

    @Resource
    private PermissionUtil permissionUtil;

    /**
     * 按当前登录创作者汇总未删除内容、文章浏览量和近一年每日发文量。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findCreatorStatistics() {
        String authorId = permissionUtil.getCurrentUserId();
        Long articleCount = articleMapper.selectCount(Wrappers.<ArticleDO>lambdaQuery()
                .eq(ArticleDO::getAuthorId, authorId)
                .eq(ArticleDO::getIsDeleted, false));
        Long wikiCount = wikiMapper.selectCount(Wrappers.<WikiDO>lambdaQuery()
                .eq(WikiDO::getAuthorId, authorId)
                .eq(WikiDO::getIsDeleted, false));
        Long memoryCount = memoryMapper.selectCount(Wrappers.<MemoryDO>lambdaQuery()
                .eq(MemoryDO::getAuthorId, authorId)
                .eq(MemoryDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode())
                .eq(MemoryDO::getType, 1));
        Long viewCount = articleMapper.selectTotalReadNumByAuthorId(authorId);
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusYears(1);
        List<ArticlePublishCountDO> publishCounts = articleMapper.selectAuthorPublishCountByDate(authorId,
                ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode(), startDate, today.plusDays(1));
        Map<LocalDate, Long> countsByDate = publishCounts.stream()
                .collect(Collectors.toMap(ArticlePublishCountDO::getDate, ArticlePublishCountDO::getCount));
        Map<String, Long> publishCalendar = new LinkedHashMap<>();
        for (LocalDate date = startDate; !date.isAfter(today); date = date.plusDays(1)) {
            publishCalendar.put(date.toString(), countsByDate.getOrDefault(date, 0L));
        }

        LocalDate pvStartDate = today.minusDays(6);
        List<StatisticsCreatorArticlePVDO> dailyPV = creatorArticlePVMapper.selectDailyCounts(authorId,
                pvStartDate, today);
        Map<LocalDate, Long> pvByDate = dailyPV.stream()
                .collect(Collectors.toMap(StatisticsCreatorArticlePVDO::getPvDate,
                        StatisticsCreatorArticlePVDO::getPvCount));
        List<String> pvDates = new ArrayList<>(7);
        List<Long> pvCounts = new ArrayList<>(7);
        for (LocalDate date = pvStartDate; !date.isAfter(today); date = date.plusDays(1)) {
            pvDates.add(date.format(Constants.MONTH_DAY_FORMATTER));
            pvCounts.add(pvByDate.getOrDefault(date, 0L));
        }
        FindDashboardPVStatisticsInfoRspVO pvStatistics = FindDashboardPVStatisticsInfoRspVO.builder()
                .pvDates(pvDates)
                .pvCounts(pvCounts)
                .build();

        FindCreatorStatisticsRspVO statistics = FindCreatorStatisticsRspVO.builder()
                .articleCount(articleCount)
                .wikiCount(wikiCount)
                .memoryCount(memoryCount)
                .viewCount(viewCount)
                .publishCalendar(publishCalendar)
                .pvStatistics(pvStatistics)
                .build();
        return Result.success(statistics);
    }
}
