package com.terminal.mp.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.constant.RedisKeyConstants;
import com.terminal.common.domain.entity.*;
import com.terminal.common.domain.mapper.*;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.event.ReadArticleEvent;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.article.MpArticleDetailReqVO;
import com.terminal.mp.model.vo.article.MpArticleDetailRspVO;
import com.terminal.mp.model.vo.article.MpArticleListReqVO;
import com.terminal.mp.model.vo.article.MpArticleListRspVO;
import com.terminal.mp.service.MpArticleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 小程序文章 Service 实现类
 */
@Slf4j
@Service
public class MpArticleServiceImpl implements MpArticleService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private ArticleContentMapper articleContentMapper;

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private ArticleCategoryRelMapper articleCategoryRelMapper;

    @Resource
    private TagMapper tagMapper;

    @Resource
    private ArticleTagRelMapper articleTagRelMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private ApplicationEventPublisher eventPublisher;

    /**
     * 查询文章分页列表。
     *
     * @param reqVO 小程序文章列表请求 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findArticlePageList(MpArticleListReqVO reqVO) {
        // 1. 查询文章
        Page<ArticleDO> page = articleMapper.selectPageList(
                reqVO.getCurrent(), reqVO.getSize(), null, null, null, null, ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode()
        );

        List<ArticleDO> records = page.getRecords();
        if (records == null || records.isEmpty()) {
            return PageResult.success(page, new ArrayList<>());
        }

        // 2. 批量查询分类和标签
        List<Long> articleIds = records.stream().map(ArticleDO::getId).collect(Collectors.toList());

        // 分类映射
        List<CategoryDO> categoryDOS = categoryMapper.selectList(
                Wrappers.<CategoryDO>lambdaQuery().eq(CategoryDO::getIsDeleted, false)
        );
        Map<Long, String> categoryIdNameMap = categoryDOS.stream()
                .collect(Collectors.toMap(CategoryDO::getId, CategoryDO::getName));

        // 文章分类关联
        List<ArticleCategoryRelDO> categoryRels = articleCategoryRelMapper.selectByArticleIds(articleIds);
        Map<Long, Long> articleCategoryIdMap = categoryRels.stream()
                .collect(Collectors.toMap(ArticleCategoryRelDO::getArticleId, ArticleCategoryRelDO::getCategoryId));

        // 标签映射
        List<TagDO> tagDOS = tagMapper.selectList(
                Wrappers.<TagDO>lambdaQuery().eq(TagDO::getIsDeleted, false)
        );
        Map<Long, String> tagIdNameMap = tagDOS.stream()
                .collect(Collectors.toMap(TagDO::getId, TagDO::getName));

        // 文章标签关联
        List<ArticleTagRelDO> tagRels = articleTagRelMapper.selectByArticleIds(articleIds);
        Map<Long, List<String>> articleTagsMap = tagRels.stream()
                .collect(Collectors.groupingBy(
                        ArticleTagRelDO::getArticleId,
                        Collectors.mapping(rel -> tagIdNameMap.getOrDefault(rel.getTagId(), ""), Collectors.toList())
                ));

        // 3. 组装 VO
        List<MpArticleListRspVO> vos = records.stream().map(item -> {
            Long categoryId = articleCategoryIdMap.get(item.getId());
            return MpArticleListRspVO.builder()
                    .id(item.getId())
                    .title(item.getTitle())
                    .cover(item.getCover())
                    .summary(item.getSummary())
                    .type(item.getType())
                    .readNum(item.getReadNum())
                    .createTime(item.getCreateTime())
                    .categoryName(categoryId != null ? categoryIdNameMap.get(categoryId) : null)
                    .tags(articleTagsMap.getOrDefault(item.getId(), new ArrayList<>()))
                    .build();
        }).collect(Collectors.toList());

        return PageResult.success(page, vos);
    }

    /**
     * 获取文章详情。
     *
     * @param reqVO 小程序文章详情请求 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findArticleDetail(MpArticleDetailReqVO reqVO) {
        Long articleId = reqVO.getArticleId();

        // 1. 查询文章
        ArticleDO article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_EXIST);
        }

        // 2. 查询正文
        ArticleContentDO content = articleContentMapper.selectByArticleId(articleId);

        // 3. 查询分类
        ArticleCategoryRelDO categoryRel = articleCategoryRelMapper.selectByArticleId(articleId);
        String categoryName = null;
        if (categoryRel != null) {
            CategoryDO category = categoryMapper.selectById(categoryRel.getCategoryId());
            categoryName = category != null ? category.getName() : null;
        }

        // 4. 查询标签
        List<ArticleTagRelDO> tagRels = articleTagRelMapper.selectByArticleId(articleId);
        List<Long> tagIds = tagRels.stream().map(ArticleTagRelDO::getTagId).collect(Collectors.toList());
        List<String> tags = new ArrayList<>();
        if (!tagIds.isEmpty()) {
            List<TagDO> tagDOS = tagMapper.selectByIds(tagIds);
            tags = tagDOS.stream().map(TagDO::getName).collect(Collectors.toList());
        }

        // 5. 处理阅读量（同一用户只累加一次）
        Long readNum = article.getReadNum();
        try {
            Long userId = StpUtil.getLoginIdAsLong();
            String key = RedisKeyConstants.buildUserIdKey(String.valueOf(articleId), userId);

            // 判断该用户是否已阅读过此文章
            boolean isRead = redisTemplate.hasKey(key);
            if (!isRead) {
                // 未阅读过，阅读量 +1
                readNum = readNum + 1;
                // 发布阅读事件
                eventPublisher.publishEvent(new ReadArticleEvent(this, articleId, article.getAuthorId()));
            }

            // 记录该用户已阅读（过期时间 24 小时）
            redisTemplate.opsForValue().set(key, System.currentTimeMillis(), 24, TimeUnit.HOURS);
        } catch (Exception e) {
            // 未登录用户，不做阅读量处理
            log.debug("用户未登录，跳过阅读量统计: articleId={}", articleId);
        }

        // 6. 组装 VO
        MpArticleDetailRspVO vo = MpArticleDetailRspVO.builder()
                .id(article.getId())
                .title(article.getTitle())
                .cover(article.getCover())
                .summary(article.getSummary())
                .content(content != null ? content.getContent() : null)
                .type(article.getType())
                .readNum(readNum)
                .createTime(article.getCreateTime())
                .categoryName(categoryName)
                .tags(tags)
                .build();

        return Result.success(vo);
    }
}
