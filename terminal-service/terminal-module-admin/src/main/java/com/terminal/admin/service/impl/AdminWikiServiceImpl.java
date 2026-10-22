package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.admin.model.vo.article.FindArticlePageListRspVO;
import com.terminal.admin.model.vo.wiki.*;
import com.terminal.admin.service.AdminWikiService;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.WikiCatalogDO;
import com.terminal.common.domain.entity.WikiDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.WikiCatalogMapper;
import com.terminal.common.domain.mapper.WikiMapper;
import com.terminal.common.enums.article.ArticleTypeEnum;
import com.terminal.common.enums.article.ArticleStatusEnum;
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
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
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
     * 新增知识库。
     *
     * @param addWikiReqVO 新增知识库VO
     * @return 响应参数工具类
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
     * 删除知识库。
     *
     * @param deleteWikiReqVO 新增知识库VO
     * @return 响应参数工具类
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
     * 知识库分页查询。
     *
     * @param findWikiPageListReqVO 查询知识库分页列表VO
     * @return 分页查询响应参数工具类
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
     * 更新知识库置顶。
     *
     * @param updateWikiIsTopReqVO 更新知识库置顶请求参数
     * @return 响应参数工具类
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
     * 更新知识库发布状态。
     *
     * @param updateWikiIsPublishReqVO 更新知识库发布状态 VO
     * @return 响应参数工具类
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
     * 更新知识库。
     *
     * @param updateWikiReqVO 更新知识库请求参数
     * @return 响应参数工具类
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
     * 查询知识库目录列表。
     *
     * @param findWikiCatalogListReqVO 查询知识库目录列表请求参数
     * @return 响应参数工具类
     */
    @Override
    public Result findWikiCatalogList(FindWikiCatalogListReqVO findWikiCatalogListReqVO) {
        Long wikiId = findWikiCatalogListReqVO.getId();
        checkWikiOwnership(wikiId);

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
     * 更新知识库目录。
     *
     * @param updateWikiCatalogReqVO 更新知识库目录数据请求VO
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateWikiCatalogs(UpdateWikiCatalogReqVO updateWikiCatalogReqVO) {
        Long wikiId = updateWikiCatalogReqVO.getId();
        checkWikiOwnership(wikiId);
        List<UpdateWikiCatalogItemReqVO> catalogs = updateWikiCatalogReqVO.getCatalogs();
        List<Long> selectedIds = validateCatalogArticles(wikiId, catalogs);
        List<Long> previousIds = wikiCatalogMapper.selectByWikiId(wikiId).stream()
                .map(WikiCatalogDO::getArticleId).filter(Objects::nonNull).distinct().collect(Collectors.toList());

        // 校验通过后才替换目录，目录和文章类型在同一个事务中更新。
        wikiCatalogMapper.deleteByWikiId(wikiId);
        if (!CollectionUtils.isEmpty(previousIds)) {
            articleMapper.updateByIds(ArticleDO.builder().type(ArticleTypeEnum.NORMAL.getValue()).build(), previousIds);
        }
        if (!CollectionUtils.isEmpty(catalogs)) {
            for (int i = 0; i < catalogs.size(); i++) {
                UpdateWikiCatalogItemReqVO catalog = catalogs.get(i);
                WikiCatalogDO parent = WikiCatalogDO.builder()
                        .wikiId(wikiId).title(catalog.getTitle().trim())
                        .level(WikiCatalogLevelEnum.ONE.getValue()).sort(i + 1)
                        .isDeleted(false).createTime(LocalDateTime.now()).updateTime(LocalDateTime.now()).build();
                wikiCatalogMapper.insert(parent);
                List<UpdateWikiCatalogItemReqVO> children = catalog.getChildren();
                if (CollectionUtils.isEmpty(children)) {
                    continue;
                }
                for (int j = 0; j < children.size(); j++) {
                    UpdateWikiCatalogItemReqVO child = children.get(j);
                    wikiCatalogMapper.insert(WikiCatalogDO.builder()
                            .wikiId(wikiId).parentId(parent.getId()).articleId(child.getArticleId())
                            .title(child.getTitle().trim()).level(WikiCatalogLevelEnum.TWO.getValue()).sort(j + 1)
                            .isDeleted(false).createTime(LocalDateTime.now()).updateTime(LocalDateTime.now()).build());
                }
            }
        }
        if (!selectedIds.isEmpty()) {
            articleMapper.updateByIds(ArticleDO.builder().type(ArticleTypeEnum.WIKI.getValue()).build(), selectedIds);
        }
        log.info("更新知识库目录，wikiId: {}，文章数量: {}", wikiId, selectedIds.size());
        return Result.success();
    }

    /**
     * 校验知识库存在、未删除且属于当前可操作用户。
     *
     * @param wikiId 知识库ID
     */
    private void checkWikiOwnership(Long wikiId) {
        WikiDO wiki = wikiMapper.selectById(wikiId);
        if (wiki == null || Boolean.TRUE.equals(wiki.getIsDeleted())) {
            throw new BizException(ResultCodeEnum.WIKI_NOT_FOUND);
        }
        permissionUtil.checkOwnership(wiki.getAuthorId());
    }

    /**
     * 批量校验目录结构、文章归属和收录状态，禁止重复收录或覆盖其他知识库。
     *
     * @param wikiId 知识库ID
     * @param catalogs 知识库目录项列表
     * @return 批量校验目录结构、文章归属和收录状态集合
     */
    private List<Long> validateCatalogArticles(Long wikiId, List<UpdateWikiCatalogItemReqVO> catalogs) {
        Set<Long> articleIds = new HashSet<>();
        if (catalogs == null) {
            throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        }
        for (UpdateWikiCatalogItemReqVO catalog : catalogs) {
            if (catalog == null || !StringUtils.hasText(catalog.getTitle()) || catalog.getArticleId() != null) {
                throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
            }
            if (CollectionUtils.isEmpty(catalog.getChildren())) {
                continue;
            }
            for (UpdateWikiCatalogItemReqVO child : catalog.getChildren()) {
                if (child == null || child.getArticleId() == null || !StringUtils.hasText(child.getTitle())
                        || !CollectionUtils.isEmpty(child.getChildren()) || !articleIds.add(child.getArticleId())) {
                    throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
                }
            }
        }
        if (articleIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<ArticleDO> articles = articleMapper.selectBatchIds(articleIds);
        if (articles.size() != articleIds.size()
                || articles.stream().anyMatch(article -> Boolean.TRUE.equals(article.getIsDeleted()))) {
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_EXIST);
        }
        if (!permissionUtil.isAdmin() && articles.stream()
                .anyMatch(article -> !Objects.equals(article.getAuthorId(), permissionUtil.getCurrentUserId()))) {
            throw new BizException(ResultCodeEnum.FORBIDDEN);
        }
        Long otherCatalogCount = wikiCatalogMapper.selectCount(Wrappers.<WikiCatalogDO>lambdaQuery()
                .in(WikiCatalogDO::getArticleId, articleIds).ne(WikiCatalogDO::getWikiId, wikiId)
                .eq(WikiCatalogDO::getIsDeleted, false));
        if (otherCatalogCount > 0) {
            throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        }
        return new ArrayList<>(articleIds);
    }

    /**
     * 只查询当前用户可收录的文章，在数据库分页前排除编辑中的已选文章。
     *
     * @param reqVO 创作者整理知识库时查询尚未选入目录的文章
     * @return 分页查询响应参数工具类
     */
    @Override
    public PageResult findMyWikiArticlePageList(FindWikiArticlePageListReqVO reqVO) {
        checkWikiOwnership(reqVO.getId());
        if (reqVO.getCurrent() == null || reqVO.getCurrent() < 1 || reqVO.getSize() == null
                || reqVO.getSize() < 1 || reqVO.getSize() > 50) {
            throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        }
        List<Long> currentIds = wikiCatalogMapper.selectByWikiId(reqVO.getId()).stream()
                .map(WikiCatalogDO::getArticleId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Page<ArticleDO> page = articleMapper.selectPage(new Page<>(reqVO.getCurrent(), reqVO.getSize()),
                Wrappers.<ArticleDO>lambdaQuery()
                        .eq(ArticleDO::getAuthorId, permissionUtil.getCurrentUserId())
                        .eq(ArticleDO::getIsDeleted, false)
                        .like(StringUtils.hasText(reqVO.getTitle()), ArticleDO::getTitle, reqVO.getTitle())
                        .notIn(!CollectionUtils.isEmpty(reqVO.getExcludedArticleIds()),
                                ArticleDO::getId, reqVO.getExcludedArticleIds())
                        .and(query -> query.eq(ArticleDO::getType, ArticleTypeEnum.NORMAL.getValue())
                                .or(!currentIds.isEmpty()).in(!currentIds.isEmpty(), ArticleDO::getId, currentIds))
                        .orderByDesc(ArticleDO::getCreateTime).orderByDesc(ArticleDO::getId));
        List<FindArticlePageListRspVO> articles = page.getRecords().stream()
                .map(article -> FindArticlePageListRspVO.builder()
                        .id(article.getId()).title(article.getTitle()).createTime(article.getCreateTime())
                        .isPublish(ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode().equals(article.getStatus()))
                        .build()).collect(Collectors.toList());
        return PageResult.success(page, articles);
    }

    /**
     * 创作者知识库列表（只查自己的）。
     *
     * @param findWikiPageListReqVO 查询知识库分页列表VO
     * @return 分页查询响应参数工具类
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
