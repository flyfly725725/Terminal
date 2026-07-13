package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.admin.model.vo.wiki.*;
import com.terminal.admin.service.AdminWikiService;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.WikiCatalogDO;
import com.terminal.common.domain.entity.WikiDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.WikiCatalogMapper;
import com.terminal.common.domain.mapper.WikiMapper;
import com.terminal.common.enums.article.ArticleTypeEnum;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.wiki.WikiCatalogLevelEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.admin.utils.PermissionUtil;
import com.terminal.common.utils.Result;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ClassName: AdminWikiServiceImpl
 * Package: com.terminal.admin.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-16 11:12
 * @Version 1.0
 */
@Service
@Slf4j
public class AdminWikiServiceImpl implements AdminWikiService {

    @Autowired
    private WikiMapper wikiMapper;

    @Autowired
    private WikiCatalogMapper wikiCatalogMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private PermissionUtil permissionUtil;

    /**
     * 新增知识库
     *
     * @param addWikiReqVO
     * @return R
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result addWiki(AddWikiReqVO addWikiReqVO) {
        //先转化DO
        WikiDO wiki = WikiDO.builder()
                .cover(addWikiReqVO.getCover())
                .summary(addWikiReqVO.getSummary())
                .title(addWikiReqVO.getTitle())
                .authorId(permissionUtil.getCurrentUserId())
                .createBy(permissionUtil.getCurrentUserId())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        //插入数据
        wikiMapper.insert(wiki);
        Long id = wiki.getId();

        //初始化默认目录
        wikiCatalogMapper.insert(WikiCatalogDO.builder().wikiId(id).title("概述").sort(1).build());
        wikiCatalogMapper.insert(WikiCatalogDO.builder().wikiId(id).title("基础").sort(2).build());

        return Result.success();
    }

    /**
     * 删除知识库
     *
     * @param deleteWikiReqVO
     * @return R
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteWiki(DeleteWikiReqVO deleteWikiReqVO) {
        Long id = deleteWikiReqVO.getId();

        // 校验数据归属
        WikiDO existingWiki = wikiMapper.selectById(id);
        if (existingWiki != null) {
            permissionUtil.checkOwnership(existingWiki.getAuthorId());
        }

        //删除知识库
        int count = wikiMapper.updateById(WikiDO.builder().id(id).isDeleted(true).build());

        //知识库不存在
        if (count == 0) {
            log.warn("知识库不存在：{}", id);
            throw new BizException(ResultCodeEnum.WIKI_NOT_FOUND);
        }

        //查询知识库的目录
        List<WikiCatalogDO> wikiCatalogDOS = wikiCatalogMapper.selectByWikiId(id);
        //过滤出所有文章id
        List<Long> articleIds = wikiCatalogDOS.stream()
                //过滤文章ID不为空且为二级目录
                .filter(wikiCatalogDO -> Objects.nonNull(wikiCatalogDO.getArticleId())
                        && Objects.equals(wikiCatalogDO.getLevel(), WikiCatalogLevelEnum.TWO))
                //提取id
                .map(WikiCatalogDO::getArticleId)
                .collect(Collectors.toList());

        //更新文章类型为普通文章
        if (!CollectionUtils.isEmpty(articleIds)) {
            articleMapper.updateByIds(ArticleDO.builder().type(ArticleTypeEnum.NORMAL.getValue()).build(), articleIds);
        }

        //删除知识库目录
        wikiCatalogMapper.deleteByWikiId(id);
        return Result.success();
    }

    /**
     * 知识库分页查询
     *
     * @param findWikiPageListReqVO
     * @return R
     */
    @Override
    public PageResult findWikiPageList(FindWikiPageListReqVO findWikiPageListReqVO) {
        //获取分页参数
        Long size = findWikiPageListReqVO.getSize();
        Long current = findWikiPageListReqVO.getCurrent();

        String title = findWikiPageListReqVO.getTitle();
        LocalDate startDate = findWikiPageListReqVO.getStartDate();
        LocalDate endDate = findWikiPageListReqVO.getEndDate();

        //分页查询
        Page<WikiDO> wikiDOPage = wikiMapper.selectPageList(current, size, title, startDate, endDate, null);

        //提取记录
        List<WikiDO> wikiDOList = wikiDOPage.getRecords();

        //转VO
        List<FindWikiPageListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(wikiDOList)) {
            vos = wikiDOList.stream()
                    .map(wikiDO -> FindWikiPageListRspVO.builder()
                            .id(wikiDO.getId())
                            .title(wikiDO.getTitle())
                            .cover(wikiDO.getCover())
                            .summary(wikiDO.getSummary())
                            .createTime(wikiDO.getCreateTime())
                            .isPublish(wikiDO.getIsPublish())
                            .isTop(wikiDO.getWeight() > 0)
                            .build()
                    ).collect(Collectors.toList());
        }
        return PageResult.success(wikiDOPage, vos);
    }

    /**
     * 更新知识库置顶
     *
     * @param updateWikiIsTopReqVO
     * @return R
     */
    @Override
    public Result updateIsTop(UpdateWikiIsTopReqVO updateWikiIsTopReqVO) {
        Boolean isTop = updateWikiIsTopReqVO.getIsTop();
        Long id = updateWikiIsTopReqVO.getId();

        Integer weight = 0;
        if (isTop) {
            //查询最大权重
            WikiDO wikiDO = wikiMapper.selectMaxWeight();
            weight = wikiDO.getWeight() + 1;
        }

        wikiMapper.updateById(WikiDO.builder().id(id).weight(weight).build());
        return Result.success();
    }

    /**
     * 更新知识库发布状态
     *
     * @param updateWikiIsPublishReqVO
     * @return R
     */
    @Override
    public Result updateIsPublish(UpdateWikiIsPublishReqVO updateWikiIsPublishReqVO) {
        Long id = updateWikiIsPublishReqVO.getId();
        Boolean isPublish = updateWikiIsPublishReqVO.getIsPublish();

        //更新发布状态
        wikiMapper.updateById(WikiDO.builder().id(id).isPublish(isPublish).build());
        return Result.success();
    }

    /**
     * 更新知识库
     *
     * @param updateWikiReqVO
     * @return R
     */
    @Override
    public Result updateWiki(UpdateWikiReqVO updateWikiReqVO) {
        // 校验数据归属
        WikiDO existingWiki = wikiMapper.selectById(updateWikiReqVO.getId());
        if (existingWiki != null) {
            permissionUtil.checkOwnership(existingWiki.getAuthorId());
        }

        WikiDO wikiDO = WikiDO.builder().id(updateWikiReqVO.getId())
                .title(updateWikiReqVO.getTitle())
                .cover(updateWikiReqVO.getCover())
                .summary(updateWikiReqVO.getSummary())
                .updateTime(LocalDateTime.now())
                .updateBy(permissionUtil.getCurrentUserId())
                .build();
        wikiMapper.updateById(wikiDO);

        return Result.success();
    }

    /**
     * 查询知识库目�?
     *
     * @param findWikiCatalogListReqVO
     * @return R
     */
    @Override
    public Result findWikiCatalogList(FindWikiCatalogListReqVO findWikiCatalogListReqVO) {
        Long wikiId = findWikiCatalogListReqVO.getId();

        //根据知识库查询目录
        List<WikiCatalogDO> wikiCatalogDOS = wikiCatalogMapper.selectByWikiId(wikiId);

        List<FindWikiCatalogListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(wikiCatalogDOS)) {
            vos = Lists.newArrayList();

            //提取一级标�?
            List<WikiCatalogDO> level1Catalogs = wikiCatalogDOS.stream()
                    .filter(wikiCatalogDO -> Objects.equals(wikiCatalogDO.getLevel(), WikiCatalogLevelEnum.ONE.getValue()))
                    .sorted(Comparator.comparing(WikiCatalogDO::getSort))
                    .collect(Collectors.toList());

            //转换为vo
            for (WikiCatalogDO catalogDO : level1Catalogs) {
                vos.add(FindWikiCatalogListRspVO.builder()
                        .id(catalogDO.getId())
                        .level(catalogDO.getLevel())
                        .articleId(catalogDO.getArticleId())
                        .title(catalogDO.getTitle())
                        .sort(catalogDO.getSort())
                        .editing(Boolean.FALSE)
                        .build());
            }

            //已有一级目录，提取二级目录
            vos.forEach(level1Catalog -> {
                Long parentId = level1Catalog.getId();

                //二级目录
                List<WikiCatalogDO> level2 = wikiCatalogDOS.stream()
                        .filter(wikiCatalog -> Objects.equals(wikiCatalog.getParentId(), parentId) &&
                                Objects.equals(wikiCatalog.getLevel(), WikiCatalogLevelEnum.TWO.getValue()))
                        .sorted(Comparator.comparing(WikiCatalogDO::getSort))
                        .collect(Collectors.toList());

                //将二级目录转换为VO
                List<FindWikiCatalogListRspVO> level2Vos = level2.stream()
                        .map(level2Catalog -> FindWikiCatalogListRspVO.builder()
                                .id(level2Catalog.getId())
                                .level(level2Catalog.getLevel())
                                .articleId(level2Catalog.getArticleId())
                                .title(level2Catalog.getTitle())
                                .sort(level2Catalog.getSort())
                                .editing(Boolean.FALSE)
                                .build())
                        .collect(Collectors.toList());
                level1Catalog.setChildren(level2Vos);
            });
        }

        return Result.success(vos);
    }

    /**
     * 更新知识库目�?
     *
     * @param updateWikiCatalogReqVO
     * @return R
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateWikiCatalogs(UpdateWikiCatalogReqVO updateWikiCatalogReqVO) {
        // 知识�?ID
        Long wikiId = updateWikiCatalogReqVO.getId();
        // 目录
        List<UpdateWikiCatalogItemReqVO> catalogs = updateWikiCatalogReqVO.getCatalogs();

        // 1. 先将此知识库中的所有文章类型更新为普通文章类型
        // 查出�?wiki 下所有的文章 ID
        List<WikiCatalogDO> wikiCatalogDOS = wikiCatalogMapper.selectByWikiId(wikiId);
        List<Long> articleIds = wikiCatalogDOS.stream()
                .filter(wikiCatalogDO -> Objects.nonNull(wikiCatalogDO.getArticleId()))
                .map(WikiCatalogDO::getArticleId).collect(Collectors.toList());

        // 更新为普通文章类型
        if (!CollectionUtils.isEmpty(articleIds)) {
            articleMapper.updateByIds(ArticleDO.builder()
                    .type(ArticleTypeEnum.NORMAL.getValue()).build(), articleIds);
        }

        // 2. 先删除所有此知识库下所有目�?
        wikiCatalogMapper.deleteByWikiId(wikiId);

        // 3. 再重新插入新的目录数
        // 若入参传入的目录不为空
        if (!CollectionUtils.isEmpty(catalogs)) {
            // 重新设置 sort 排序字段的值
            // 一级目录
            for (int i = 0; i < catalogs.size(); i++) {
                UpdateWikiCatalogItemReqVO vo = catalogs.get(i);
                List<UpdateWikiCatalogItemReqVO> children = vo.getChildren();
                vo.setSort(i + 1);
                if (!CollectionUtils.isEmpty(children)) {
                    for (int j = 0; j < children.size(); j++) {
                        children.get(j).setSort(j + 1);
                    }
                }
            }

            // VO --> WikiCatalogDO
            catalogs.forEach(catalog -> {
                // 一级目录
                WikiCatalogDO wikiCatalogDO = WikiCatalogDO.builder()
                        .wikiId(wikiId)
                        .title(catalog.getTitle())
                        .level(WikiCatalogLevelEnum.ONE.getValue())
                        .sort(catalog.getSort())
                        .build();
                // 添加一级目录
                wikiCatalogMapper.insert(wikiCatalogDO);

                // 一级目录ID
                Long catalogId = wikiCatalogDO.getId();

                // 获取下面的二级目录
                List<UpdateWikiCatalogItemReqVO> children = catalog.getChildren();
                // 需要被更新 type 字段的所有文�?ID
                List<Long> updateArticleIds = Lists.newArrayList();
                if (!CollectionUtils.isEmpty(children)) {
                    List<WikiCatalogDO> level2Catalogs = Lists.newArrayList();
                    // VO --> WikiCatalogDO
                    children.forEach(child -> {
                        level2Catalogs.add(WikiCatalogDO.builder()
                                .wikiId(wikiId)
                                .title(child.getTitle())
                                .level(WikiCatalogLevelEnum.TWO.getValue())
                                .sort(child.getSort())
                                .articleId(child.getArticleId())
                                .parentId(catalogId)
                                .createTime(LocalDateTime.now())
                                .updateTime(LocalDateTime.now())
                                .isDeleted(Boolean.FALSE)
                                .build());

                        updateArticleIds.add(child.getArticleId());
                    });

                    // 批量插入二级目录数据
                    for (WikiCatalogDO level2Catalog : level2Catalogs) {
                        wikiCatalogMapper.insert(level2Catalog);
                    }

                    // 更新相关文章类型 字段，知识库类型
                    articleMapper.updateByIds(ArticleDO.builder()
                            .type(ArticleTypeEnum.WIKI.getValue()).build(), updateArticleIds);
                }
            });
        }

        return Result.success();
    }

    /**
     * 创作者知识库列表（只查自己的）
     */
    @Override
    public PageResult findMyWikiPageList(FindWikiPageListReqVO findWikiPageListReqVO) {
        //获取分页参数
        Long size = findWikiPageListReqVO.getSize();
        Long current = findWikiPageListReqVO.getCurrent();
        String title = findWikiPageListReqVO.getTitle();
        LocalDate startDate = findWikiPageListReqVO.getStartDate();
        LocalDate endDate = findWikiPageListReqVO.getEndDate();

        //分页查询，只查自己的
        Page<WikiDO> wikiDOPage = wikiMapper.selectPageList(current, size, title, startDate, endDate, null, permissionUtil.getCurrentUserId());

        //提取记录
        List<WikiDO> wikiDOList = wikiDOPage.getRecords();

        //转VO
        List<FindWikiPageListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(wikiDOList)) {
            vos = wikiDOList.stream()
                    .map(wikiDO -> FindWikiPageListRspVO.builder()
                            .id(wikiDO.getId())
                            .title(wikiDO.getTitle())
                            .cover(wikiDO.getCover())
                            .summary(wikiDO.getSummary())
                            .createTime(wikiDO.getCreateTime())
                            .isPublish(wikiDO.getIsPublish())
                            .isTop(wikiDO.getWeight() > 0)
                            .build()
                    ).collect(Collectors.toList());
        }
        return PageResult.success(wikiDOPage, vos);
    }
}
