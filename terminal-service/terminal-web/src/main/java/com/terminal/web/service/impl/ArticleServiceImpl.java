package com.terminal.web.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.common.event.ReadArticleEvent;
import com.terminal.common.constant.RedisKeyConstants;
import com.terminal.common.domain.entity.*;
import com.terminal.common.domain.mapper.*;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.IpUtil;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.RedisUtil;
import com.terminal.common.utils.Result;
import com.terminal.web.markdown.MarkdownHelper;
import com.terminal.web.model.vo.article.*;
import com.terminal.web.model.vo.category.FindCategoryListRspVO;
import com.terminal.web.model.vo.tag.FindTagListRspVO;
import com.terminal.web.service.ArticleService;
import com.terminal.web.utils.MarkdownStatsUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * ClassName: ArticleServiceImpl
 * Package: com.terminal.weblog.web.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-17 20:27
 * @Version 1.0
 */

@Service
@Slf4j
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ArticleContentMapper articleContentMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ArticleCategoryRelMapper articleCategoryRelMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private ArticleTagRelMapper articleTagRelMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ArticleLikeMapper articleLikeMapper;

    @Autowired
    private ArticleFavoriteMapper articleFavoriteMapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 查询文章分页列表。
     *
     * @param findIndexArticlePageListReqVO 首页查询文章分页 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findArticlePageList(FindIndexArticlePageListReqVO findIndexArticlePageListReqVO) {
        //1.查询文章
        Long current = findIndexArticlePageListReqVO.getCurrent();
        Long size = findIndexArticlePageListReqVO.getSize();
        Page<ArticleDO> articleDoPage = articleMapper.selectPageList(current, size, null, null, null, null, ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode());

        //分页数据
        List<ArticleDO> records = articleDoPage.getRecords();

        //封装文章数据
        List<FindIndexArticlePageListRspVO> vos = new ArrayList<>();
        if (!CollectionUtils.isEmpty(records)) {
            //将实体转为VO
            records.forEach(item -> {
                FindIndexArticlePageListRspVO articleVO = FindIndexArticlePageListRspVO.builder()
                        .id(item.getId())
                        .title(item.getTitle())
                        .sourceType(item.getSourceType())
                        .summary(item.getSummary())
                        .cover(item.getCover())
                        .readNum(item.getReadNum().intValue())
                        .isTop(item.getWeight() > 0)//判断是否置顶
                        .createTime(item.getCreateTime())
                        .build();
                vos.add(articleVO);
            });

            //获取所有id的集合
            List<Long> articleIds = records.stream().map(ArticleDO::getId).collect(Collectors.toList());

            //2.设置对应分类
            //查询所有的分类,并转换为map，方便后续获取分类名
            List<CategoryDO> categoryDOS = categoryMapper.selectList(Wrappers.<CategoryDO>lambdaQuery().eq(CategoryDO::getIsDeleted, false));
            Map<Long, String> categoryIdNameMap = categoryDOS.stream().collect(Collectors.toMap(CategoryDO::getId, CategoryDO::getName));
            //根据文章id批量查询所关联的分类
            List<ArticleCategoryRelDO> articleCategoryRelDOList = articleCategoryRelMapper.selectByArticleIds(articleIds);

            vos.forEach(item -> {
                //获取文章id
                Long id = item.getId();

                //过滤出文章分类的关联数据，文章只能有一个分类使用findAny()遍历到元素即返回，无需遍历所有元素
                Optional<ArticleCategoryRelDO> optional = articleCategoryRelDOList.stream().filter(categoryRel -> Objects.equals(categoryRel.getArticleId(), id)).findAny();
                //判断是否存在
                if (optional.isPresent()) {
                    ArticleCategoryRelDO categoryRelDO = optional.get();
                    Long categoryId = categoryRelDO.getCategoryId();
                    String categoryName = categoryIdNameMap.get(categoryId);

                    FindCategoryListRspVO categoryListRspVO = FindCategoryListRspVO.builder()
                            .id(categoryId)
                            .name(categoryName)
                            .build();
                    //封装分类到文章VO
                    item.setCategory(categoryListRspVO);
                }

            });

            //3.设置对应标签
            //查询所有标签，转为map
            List<TagDO> tagDOList = tagMapper.selectList(Wrappers.<TagDO>lambdaQuery().eq(TagDO::getIsDeleted, false));
            Map<Long, String> tagIdNameMap = tagDOList.stream().collect(Collectors.toMap(TagDO::getId, TagDO::getName));
            //根据文章id批量查询所关联的标签
            List<ArticleTagRelDO> articleTagRelDOList = articleTagRelMapper.selectByArticleIds(articleIds);

            vos.forEach(item -> {
                Long id = item.getId();
                //过滤出文章标签关联数据
                List<ArticleTagRelDO> articleTagList = articleTagRelDOList.stream().filter(tagRel -> Objects.equals(tagRel.getArticleId(), id)).collect(Collectors.toList());

                //封装标签数据
                ArrayList<FindTagListRspVO> findTagListRspList = Lists.newArrayList();

                articleTagList.forEach(tagRel -> {
                    FindTagListRspVO tagListRspVO = FindTagListRspVO.builder()
                            .id(tagRel.getTagId())
                            .name(tagIdNameMap.get(tagRel.getTagId()))
                            .build();

                    findTagListRspList.add(tagListRspVO);
                });
                item.setTags(findTagListRspList);
            });

            //4.批量设置作者昵称和头像
            List<String> authorIds = records.stream()
                    .map(ArticleDO::getAuthorId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(authorIds)) {
                List<SysUserDO> userList = sysUserMapper.selectBatchIds(authorIds);
                Map<String, SysUserDO> userIdMap = userList.stream()
                        .collect(Collectors.toMap(SysUserDO::getUuid, user -> user, (a, b) -> a));
                for (int i = 0; i < records.size(); i++) {
                    String authorId = records.get(i).getAuthorId();
                    SysUserDO author = userIdMap.get(authorId);
                    if (author != null) {
                        vos.get(i).setAuthor(author.getNickName());
                        vos.get(i).setAuthorAvatar(author.getAvatar());
                    }
                }
            }
        }

        //返回数据
        return PageResult.success(articleDoPage, vos);
    }

    /**
     * 获取文章详情。
     *
     * @param findArticleDetailReqVO 查询文章详情 VO
     * @param request HTTP请求
     * @return 响应参数工具类
     */
    @Override
    public Result findArticleDetail(FindArticleDetailReqVO findArticleDetailReqVO, HttpServletRequest request) {
        Long articleId = findArticleDetailReqVO.getArticleId();

        ArticleDO articleDO = articleMapper.selectById(articleId);

        // 判断文章是否存在
        if (Objects.isNull(articleDO) || Boolean.TRUE.equals(articleDO.getIsDeleted())) {
            log.warn("==> 该文章不存在, articleId: {}", articleId);
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_EXIST);
        }

        boolean isLoggedIn = StpUtil.isLogin();
        String userUuid = isLoggedIn ? StpUtil.getLoginIdAsString() : null;
        boolean isAuthor = isLoggedIn && Objects.equals(articleDO.getAuthorId(), userUuid);

        // 管理预览先核验权限，仅管理员或创作者本人可查看草稿。
        boolean isManagementPreview = Boolean.TRUE.equals(findArticleDetailReqVO.getPreview())
                && isLoggedIn
                && (StpUtil.hasRole("ADMIN") || (isAuthor && StpUtil.hasRole("CREATOR")));
        boolean isDraftPreview = isManagementPreview
                && Objects.equals(articleDO.getStatus(), ArticleStatusEnum.ARTICLE_STATUS_DRAFT.getCode());
        if (!Objects.equals(articleDO.getStatus(), ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode())
                && !isDraftPreview) {
            log.warn("==> 该文章不存在, articleId: {}", articleId);
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_EXIST);
        }

        // 查询正文
        ArticleContentDO articleContentDO = articleContentMapper.selectByArticleId(articleId);
        String content = articleContentDO.getContent();

        // 计算 md 正文字数
        Integer totalWords = MarkdownStatsUtil.calculateWordCount(content);
        // DO 转 VO
        boolean markdownOnly = Boolean.TRUE.equals(findArticleDetailReqVO.getMarkdownOnly());
        FindArticleDetailRspVO vo = FindArticleDetailRspVO.builder()
                .title(articleDO.getTitle())
                .sourceType(articleDO.getSourceType())
                .sourceUrl(articleDO.getSourceUrl())
                .summary(articleDO.getSummary())
                .createTime(articleDO.getCreateTime())
                .content(markdownOnly ? null : MarkdownHelper.convertMarkdown2Html(content))
                .markdownContent(markdownOnly ? content : null)
                .readNum(articleDO.getReadNum())
                .commentNum(defaultCount(articleDO.getCommentNum()))
                .likeNum(defaultCount(articleDO.getLikeNum()))
                .favoriteNum(defaultCount(articleDO.getFavoriteNum()))
                .isLiked(false)
                .isFavorited(false)
                .isLoggedIn(isLoggedIn)
                .canEdit(isAuthor && (StpUtil.hasRole("ADMIN") || StpUtil.hasRole("CREATOR")))
                .totalWords(totalWords)
                .readTime(MarkdownStatsUtil.calculateReadingTime(totalWords))
                .build();

        if (isLoggedIn) {
            vo.setIsLiked(articleLikeMapper.isLiked(articleId, userUuid));
            vo.setIsFavorited(articleFavoriteMapper.isFavorited(articleId, userUuid));
        }

        // 查询公开作者信息
        if (Objects.nonNull(articleDO.getAuthorId())) {
            SysUserDO authorDO = sysUserMapper.selectById(articleDO.getAuthorId());
            if (Objects.nonNull(authorDO)) {
                vo.setAuthor(authorDO.getNickName());
                vo.setAuthorAvatar(authorDO.getAvatar());
                vo.setAuthorRemark(authorDO.getRemark());
                vo.setAuthorGender(authorDO.getGender());
                vo.setAuthorOccupation(authorDO.getOccupation());
            }
        }

        // 查询所属分类
        ArticleCategoryRelDO articleCategoryRelDO = articleCategoryRelMapper.selectByArticleId(articleId);
        CategoryDO categoryDO = categoryMapper.selectById(articleCategoryRelDO.getCategoryId());
        vo.setCategoryId(categoryDO.getId());
        vo.setCategoryName(categoryDO.getName());

        // 查询标签
        List<ArticleTagRelDO> articleTagRelDOS = articleTagRelMapper.selectByArticleId(articleId);
        List<Long> tagIds = articleTagRelDOS.stream().map(ArticleTagRelDO::getTagId).collect(Collectors.toList());
        List<TagDO> tagDOS = tagMapper.selectByIds(tagIds);

        // 标签 DO 转 VO
        List<FindTagListRspVO> tagVOS = tagDOS.stream()
                .map(tagDO -> FindTagListRspVO.builder().id(tagDO.getId()).name(tagDO.getName()).build())
                .collect(Collectors.toList());
        vo.setTags(tagVOS);

        // 上一篇
        ArticleDO preArticleDO = articleMapper.selectPreArticle(articleId);
        if (Objects.nonNull(preArticleDO)) {
            FindPreNextArticleRspVO preArticleVO = FindPreNextArticleRspVO.builder()
                    .articleId(preArticleDO.getId())
                    .articleTitle(preArticleDO.getTitle())
                    .build();
            vo.setPreArticle(preArticleVO);
        }

        // 下一篇
        ArticleDO nextArticleDO = articleMapper.selectNextArticle(articleId);
        if (Objects.nonNull(nextArticleDO)) {
            FindPreNextArticleRspVO nextArticleVO = FindPreNextArticleRspVO.builder()
                    .articleId(nextArticleDO.getId())
                    .articleTitle(nextArticleDO.getTitle())
                    .build();
            vo.setNextArticle(nextArticleVO);
        }

        if (!isManagementPreview) {
            // 普通阅读保持原有 IP 去重统计，管理预览不占用去重记录。
            String ip = IpUtil.getIpAddress(request);
            String key = RedisKeyConstants.buildIpKey(String.valueOf(articleId), ip);
            boolean isRead = redisUtil.hasKey(key);
            if (!isRead) {
                vo.setReadNum(vo.getReadNum() + 1);
                eventPublisher.publishEvent(new ReadArticleEvent(this, articleId, articleDO.getAuthorId()));
            }
            redisUtil.set(key, System.currentTimeMillis(), 24, TimeUnit.HOURS);
        }
        return Result.success(vo);
    }

    /**
     * 将未初始化的互动计数转换为零，供响应使用。
     *
     * @param count 数量
     * @return 非空互动计数
     */
    private Long defaultCount(Long count) {
        return count == null ? 0L : count;
    }
}
