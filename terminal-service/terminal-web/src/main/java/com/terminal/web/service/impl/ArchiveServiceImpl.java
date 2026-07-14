package com.terminal.web.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.google.common.collect.Lists;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.archive.FindArchiveArticlePageListReqVO;
import com.terminal.web.model.vo.archive.FindArchiveArticlePageListRspVO;
import com.terminal.web.model.vo.archive.FindArchiveArticleRspVO;
import com.terminal.web.service.ArchiveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ClassName: ArchiveServiceImpl
 * Package: com.terminal.weblog.web.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-23 10:25
 * @Version 1.0
 */
@Service
@Slf4j
public class ArchiveServiceImpl implements ArchiveService {

    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 获取文章归档分页数据
     *
     * @param findArchiveArticlePageListReqVO
     * @return
     */
    @Override
    public Result findArchivePageList(FindArchiveArticlePageListReqVO findArchiveArticlePageListReqVO) {
        Long current = findArchiveArticlePageListReqVO.getCurrent();
        Long size = findArchiveArticlePageListReqVO.getSize();

        //查询文章
        //Page<ArticleDO> page = articleMapper.selectPageList(current, size, null, null, null, null);
        //List<ArticleDO> articleList = page.getRecords();

        List<ArticleDO> articleList = List.of();
        if (StpUtil.isLogin()) {
            articleList = articleMapper.selectAllArticleListByUserId(StpUtil.getLoginIdAsString());
        } else {
            articleList = articleMapper.selectAllArticleList();
        }

        //
        ArrayList<FindArchiveArticlePageListRspVO> vos = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(articleList)) {
            //封装数据
            List<FindArchiveArticleRspVO> archiveArticleRspVOS = articleList.stream()
                    .sorted(Comparator.comparing(ArticleDO::getCreateTime).reversed())
                    .map(article ->
                            FindArchiveArticleRspVO.builder()
                                    .id(article.getId())
                                    .title(article.getTitle())
                                    .cover(article.getCover())
                                    .createDate(LocalDate.from(article.getCreateTime()))
                                    .createMonth(YearMonth.from(article.getCreateTime().toLocalDate()))
                                    .build())
                    .collect(Collectors.toList());

            // 按创建的月份进行分组
            Map<YearMonth, List<FindArchiveArticleRspVO>> map = archiveArticleRspVOS.stream().collect(Collectors.groupingBy(FindArchiveArticleRspVO::getCreateMonth));

            // 使用 TreeMap 按月份倒序排列
            Map<YearMonth, List<FindArchiveArticleRspVO>> sortedMap = new TreeMap<>(Collections.reverseOrder());
            sortedMap.putAll(map);

            sortedMap.forEach((k, v) -> vos.add(FindArchiveArticlePageListRspVO.builder().month(k).articles(v).build()));
        }
        //return PageResult.success(page, vos);
        return Result.success(vos);
    }
}
