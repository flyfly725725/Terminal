package com.terminal.mp.service.impl;

import com.google.common.collect.Lists;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.archive.MpArchiveListReqVO;
import com.terminal.mp.service.MpArchiveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 小程序归档 Service 实现类
 */
@Slf4j
@Service
public class MpArchiveServiceImpl implements MpArchiveService {

    @Resource
    private ArticleMapper articleMapper;

    /**
     * 获取归档分页列表。
     *
     * @param reqVO 小程序归档列表请求 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findArchivePageList(MpArchiveListReqVO reqVO) {
        // 查询所有文章
        List<ArticleDO> articleList = articleMapper.selectAllArticleList();
        if (CollectionUtils.isEmpty(articleList)) {
            return Result.success(new ArrayList<>());
        }

        // 转换为归档 VO
        List<Map<String, Object>> archiveArticles = articleList.stream()
                .sorted(Comparator.comparing(ArticleDO::getCreateTime).reversed())
                .map(article -> {
                    Map<String, Object> vo = new HashMap<>();
                    vo.put("id", article.getId());
                    vo.put("title", article.getTitle());
                    vo.put("cover", article.getCover());
                    vo.put("createDate", LocalDate.from(article.getCreateTime()));
                    vo.put("createMonth", YearMonth.from(article.getCreateTime().toLocalDate()));
                    return vo;
                })
                .collect(Collectors.toList());

        // 按月份分组
        Map<YearMonth, List<Map<String, Object>>> groupByMonth = archiveArticles.stream()
                .collect(Collectors.groupingBy(vo -> (YearMonth) vo.get("createMonth")));

        // 按月份倒序排列
        Map<YearMonth, List<Map<String, Object>>> sortedMap = new TreeMap<>(Collections.reverseOrder());
        sortedMap.putAll(groupByMonth);

        // 组装结果
        List<Map<String, Object>> vos = Lists.newArrayList();
        sortedMap.forEach((month, articles) -> {
            Map<String, Object> group = new HashMap<>();
            group.put("month", month);
            group.put("articles", articles.stream()
                    .map(article -> {
                        Map<String, Object> item = new HashMap<>();
                        item.put("id", article.get("id"));
                        item.put("title", article.get("title"));
                        item.put("cover", article.get("cover"));
                        item.put("createDate", article.get("createDate"));
                        return item;
                    })
                    .collect(Collectors.toList()));
            vos.add(group);
        });

        return Result.success(vos);
    }
}
