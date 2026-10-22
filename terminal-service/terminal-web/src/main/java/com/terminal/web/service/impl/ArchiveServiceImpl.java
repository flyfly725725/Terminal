package com.terminal.web.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.enums.article.ArticleStatusEnum;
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
     * 获取文章归档分页数据。
     *
     * @param findArchiveArticlePageListReqVO 文章归档分页 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findArchivePageList(FindArchiveArticlePageListReqVO findArchiveArticlePageListReqVO) {
        // 归档只展示已发布且未删除的文章，登录用户继续沿用本人文章的查询范围。
        boolean loggedIn = StpUtil.isLogin();
        List<ArticleDO> articleList = articleMapper.selectList(Wrappers.<ArticleDO>lambdaQuery()
                .eq(ArticleDO::getIsDeleted, false)
                .eq(ArticleDO::getStatus, ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode())
                .eq(loggedIn, ArticleDO::getAuthorId, loggedIn ? StpUtil.getLoginIdAsString() : null));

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
        return Result.success(vos);
    }
}
