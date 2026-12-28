package com.terminal.mp.service.impl;

import com.google.common.collect.Lists;
import com.terminal.common.domain.entity.WikiCatalogDO;
import com.terminal.common.domain.entity.WikiDO;
import com.terminal.common.domain.mapper.WikiCatalogMapper;
import com.terminal.common.domain.mapper.WikiMapper;
import com.terminal.common.enums.wiki.WikiCatalogLevelEnum;
import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.wiki.MpWikiArticlePreNextReqVO;
import com.terminal.mp.model.vo.wiki.MpWikiCatalogListReqVO;
import com.terminal.mp.service.MpWikiService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 小程序知识库 Service 实现类
 */
@Service
public class MpWikiServiceImpl implements MpWikiService {

    @Resource
    private WikiMapper wikiMapper;

    @Resource
    private WikiCatalogMapper wikiCatalogMapper;

    /**
     * 获取知识库列表。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findWikiList() {
        // 获取已发布知识库
        List<WikiDO> wikiDOS = wikiMapper.selectPublished();
        if (CollectionUtils.isEmpty(wikiDOS)) {
            return Result.success(new ArrayList<>());
        }

        // 组装 VO
        List<Map<String, Object>> vos = wikiDOS.stream()
                .map(wiki -> {
                    Map<String, Object> vo = new HashMap<>();
                    vo.put("id", wiki.getId());
                    vo.put("title", wiki.getTitle());
                    vo.put("cover", wiki.getCover());
                    vo.put("summary", wiki.getSummary());
                    vo.put("isTop", wiki.getWeight() > 0);

                    // 获取文章数量
                    Long articleCount = wikiCatalogMapper.selectSumByWikiId(wiki.getId());
                    vo.put("articleCount", articleCount);

                    // 获取第一篇文章 ID
                    WikiCatalogDO firstArticle = wikiCatalogMapper.selectFirstArticleId(wiki.getId());
                    vo.put("firstArticleId", firstArticle != null ? firstArticle.getArticleId() : null);

                    return vo;
                })
                .collect(Collectors.toList());

        return Result.success(vos);
    }

    /**
     * 获取知识库目录列表。
     *
     * @param reqVO 小程序知识库目录列表请求 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findWikiCatalogList(MpWikiCatalogListReqVO reqVO) {
        Long wikiId = reqVO.getId();

        // 获取当前知识库所有目录
        List<WikiCatalogDO> catalogDOS = wikiCatalogMapper.selectByWikiId(wikiId);
        if (CollectionUtils.isEmpty(catalogDOS)) {
            return Result.success(new ArrayList<>());
        }

        // 组装目录树
        List<Map<String, Object>> vos = Lists.newArrayList();

        // 过滤一级目录
        List<WikiCatalogDO> level1Catalogs = catalogDOS.stream()
                .filter(catalog -> Objects.equals(catalog.getLevel(), WikiCatalogLevelEnum.ONE.getValue()))
                .sorted(Comparator.comparing(WikiCatalogDO::getSort))
                .collect(Collectors.toList());

        // 封装一级目录
        for (WikiCatalogDO level1 : level1Catalogs) {
            Map<String, Object> vo = new HashMap<>();
            vo.put("id", level1.getId());
            vo.put("articleId", level1.getArticleId());
            vo.put("title", level1.getTitle());
            vo.put("level", level1.getLevel());

            // 构造二级目录
            List<WikiCatalogDO> level2Catalogs = catalogDOS.stream()
                    .filter(catalog -> Objects.equals(catalog.getParentId(), level1.getId())
                            && Objects.equals(catalog.getLevel(), WikiCatalogLevelEnum.TWO.getValue()))
                    .sorted(Comparator.comparing(WikiCatalogDO::getSort))
                    .collect(Collectors.toList());

            if (!CollectionUtils.isEmpty(level2Catalogs)) {
                List<Map<String, Object>> children = level2Catalogs.stream()
                        .map(level2 -> {
                            Map<String, Object> child = new HashMap<>();
                            child.put("id", level2.getId());
                            child.put("articleId", level2.getArticleId());
                            child.put("title", level2.getTitle());
                            child.put("level", level2.getLevel());
                            return child;
                        })
                        .collect(Collectors.toList());
                vo.put("children", children);
            }

            vos.add(vo);
        }

        return Result.success(vos);
    }

    /**
     * 获取知识库文章上下篇。
     *
     * @param reqVO 小程序知识库文章上下篇请求 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findWikiArticlePreNext(MpWikiArticlePreNextReqVO reqVO) {
        Long wikiId = reqVO.getId();
        Long articleId = reqVO.getArticleId();

        Map<String, Object> result = new HashMap<>();

        WikiCatalogDO currentCatalog = wikiCatalogMapper.selectByWikiIdAndArticleId(wikiId, articleId);
        if (currentCatalog == null) {
            return Result.success(result);
        }

        // 查询上一篇文章
        WikiCatalogDO preArticle = wikiCatalogMapper.selectPreArticle(wikiId, currentCatalog.getId());
        if (preArticle != null) {
            Map<String, Object> pre = new HashMap<>();
            pre.put("articleId", preArticle.getArticleId());
            pre.put("articleTitle", preArticle.getTitle());
            result.put("preArticle", pre);
        }

        // 查询下一篇文章
        WikiCatalogDO nextArticle = wikiCatalogMapper.selectNextArticle(wikiId, currentCatalog.getId());
        if (nextArticle != null) {
            Map<String, Object> next = new HashMap<>();
            next.put("articleId", nextArticle.getArticleId());
            next.put("articleTitle", nextArticle.getTitle());
            result.put("nextArticle", next);
        }

        return Result.success(result);
    }
}
