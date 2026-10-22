package com.terminal.web.service.impl;

import com.terminal.common.domain.entity.WikiCatalogDO;
import com.terminal.common.domain.entity.WikiDO;
import com.terminal.common.domain.mapper.WikiCatalogMapper;
import com.terminal.common.domain.mapper.WikiMapper;
import com.terminal.common.enums.wiki.WikiCatalogLevelEnum;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.article.FindPreNextArticleRspVO;
import com.terminal.web.model.vo.wiki.*;
import com.terminal.web.service.WikiService;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ClassName: WikiServiceImpl
 * Package: com.terminal.web.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 26-1-20 10:23
 * @Version 1.0
 */
@Service
public class WikiServiceImpl implements WikiService {

    @Autowired
    private WikiMapper wikiMapper;
    @Autowired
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

        List<FindWikiListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(wikiDOS)) {
            vos = wikiDOS.stream()
                    .map(wikiDO -> FindWikiListRspVO.builder()
                            .id(wikiDO.getId())
                            .cover(wikiDO.getCover())
                            .title(wikiDO.getTitle())
                            .summary(wikiDO.getSummary())
                            .isTop(wikiDO.getWeight() > 0)
                            .build())
                    .collect(Collectors.toList());

            //设置每个知识库的第一篇文章ID
            vos.forEach(vo -> {
                Long wikiId = vo.getId();
                WikiCatalogDO wikiCatalogDO = wikiCatalogMapper.selectFirstArticleId(wikiId);
                vo.setArticleCount(wikiCatalogMapper.selectSumByWikiId(wikiId));
                vo.setFirstArticleId(Objects.nonNull(wikiCatalogDO) ? wikiCatalogDO.getArticleId() : null);
            });
        }

        return Result.success(vos);
    }

    /**
     * 获取知识库目录列表。
     *
     * @param findWikiCatalogListReqVO 知识库目录查询请求
     * @return 响应参数工具类
     */
    @Override
    public Result findWikiCatalogList(FindWikiCatalogListReqVO findWikiCatalogListReqVO) {
        //获取知识库id
        Long wikiId = findWikiCatalogListReqVO.getId();

        //获取当前知识库所有目录
        List<WikiCatalogDO> catalogDOS = wikiCatalogMapper.selectByWikiId(wikiId);

        // 封装数据
        List<FindWikiCatalogListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(catalogDOS)) {
            vos = Lists.newArrayList();

            List<WikiCatalogDO> leve1Catalogs = catalogDOS.stream()
                    // 过滤出一级目录
                    .filter(catalogDO -> Objects.equals(catalogDO.getLevel(), WikiCatalogLevelEnum.ONE.getValue()))
                    .sorted(Comparator.comparing(WikiCatalogDO::getSort))
                    .collect(Collectors.toList());

            //分装一级目录
            for (WikiCatalogDO leve1Catalog : leve1Catalogs) {
                vos.add(FindWikiCatalogListRspVO.builder()
                        .id(leve1Catalog.getId())
                        .articleId(leve1Catalog.getArticleId())
                        .title(leve1Catalog.getTitle())
                        .level(leve1Catalog.getLevel())
                        .build());
            }

            //构造二级目录
            vos.forEach(leve1Catalog -> {
                //一级目录id
                Long parentId = leve1Catalog.getId();

                List<WikiCatalogDO> level2CatalogDOS = catalogDOS.stream()
                        .filter(catalogDO -> Objects.equals(catalogDO.getParentId(), parentId)
                                && Objects.equals(catalogDO.getLevel(), WikiCatalogLevelEnum.TWO.getValue()))
                        .sorted(Comparator.comparing(WikiCatalogDO::getSort))
                        .collect(Collectors.toList());

                //封装子目录
                if (!CollectionUtils.isEmpty(level2CatalogDOS)) {
                    List<FindWikiCatalogListRspVO> level2Catalogs = level2CatalogDOS.stream()
                            .map(catalogDO -> FindWikiCatalogListRspVO.builder()
                                    .id(catalogDO.getId())
                                    .articleId(catalogDO.getArticleId())
                                    .title(catalogDO.getTitle())
                                    .level(catalogDO.getLevel())
                                    .build())
                            .collect(Collectors.toList());
                    leve1Catalog.setChildren(level2Catalogs);
                }
            });
        }
        return Result.success(vos);
    }

    /**
     * 读取知识库当前文章前后的相邻目录文章。
     *
     * @param findWikiArticlePreNextReqVO 知识库文章上下篇查询请求
     * @return 响应参数工具类
     */
    @Override
    public Result findWikiArticlePreNext(FindWikiArticlePreNextReqVO findWikiArticlePreNextReqVO) {
        // 知识库ID
        Long wikiId = findWikiArticlePreNextReqVO.getId();
        // 文章ID
        Long articleId = findWikiArticlePreNextReqVO.getArticleId();

        FindWikiArticlePreNextRspVO vo = new FindWikiArticlePreNextRspVO();

        WikiCatalogDO wikiCatalogDO = wikiCatalogMapper.selectByWikiIdAndArticleId(wikiId, articleId);

        if (wikiCatalogDO == null) {
            return Result.success(vo);
        }

        // 查询上一篇文章
        WikiCatalogDO preArticleDO = wikiCatalogMapper.selectPreArticle(wikiId, wikiCatalogDO.getId());
        //封装VO
        if (Objects.nonNull(preArticleDO)) {
            FindPreNextArticleRspVO preArticleVO = FindPreNextArticleRspVO.builder()
                    .articleId(preArticleDO.getArticleId())
                    .articleTitle(preArticleDO.getTitle())
                    .build();
            vo.setPreArticle(preArticleVO);
        }

        // 查询下一篇文章
        WikiCatalogDO nextArticleDO = wikiCatalogMapper.selectNextArticle(wikiId, wikiCatalogDO.getId());
        if (Objects.nonNull(nextArticleDO)) {
            FindPreNextArticleRspVO nextArticleVO = FindPreNextArticleRspVO.builder()
                    .articleId(nextArticleDO.getArticleId())
                    .articleTitle(nextArticleDO.getTitle())
                    .build();
            vo.setNextArticle(nextArticleVO);
        }

        return Result.success(vo);
    }
}
