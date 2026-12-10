package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.terminal.admin.event.DeleteArticleEvent;
import com.terminal.admin.event.PublishArticleEvent;
import com.terminal.admin.event.UpdateArticleEvent;
import com.terminal.admin.model.vo.article.*;
import com.terminal.admin.service.AdminArticleService;
import com.terminal.admin.utils.PermissionUtil;
import com.terminal.common.domain.entity.*;
import com.terminal.common.domain.mapper.*;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.common.enums.article.ArticleSourceTypeEnum;
import com.terminal.common.event.ReadArticleEvent;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.DeepSeekUtil;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ClassName: AdminArticleServiceImpl
 * Package: com.terminal.weblog.admin.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-13 21:19
 * @Version 1.0
 */
@Service
@Slf4j
public class AdminArticleServiceImpl extends ServiceImpl<ArticleMapper, ArticleDO> implements AdminArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Autowired
    private ArticleContentMapper articleContentMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private ArticleTagRelMapper articleTagRelMapper;

    @Autowired
    private ArticleCategoryRelMapper articleCategoryRelMapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Resource
    private DeepSeekUtil deepSeekUtil;

    @Resource
    private PermissionUtil permissionUtil;

    /**
     * 文章发布。
     *
     * @param publishArticleReqVO 发布文章 VO
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class) //开启事务
    public Result publishArticle(PublishArticleReqVO publishArticleReqVO) {
        Integer sourceType = publishArticleReqVO.getSourceType() == null
                ? ArticleSourceTypeEnum.ORIGINAL.getValue() : publishArticleReqVO.getSourceType();
        String sourceUrl = normalizeArticleSource(sourceType, publishArticleReqVO.getSourceUrl(),
                publishArticleReqVO.getStatus());

        //生成摘要
        if (publishArticleReqVO.getSummary() == null || publishArticleReqVO.getSummary().isBlank()) {
            deepSeekUtil.tryGenerateSummary(publishArticleReqVO.getContent())
                    .ifPresent(publishArticleReqVO::setSummary);
        }

        //先存储文章表
        ArticleDO article = ArticleDO.builder()
                .title(publishArticleReqVO.getTitle())
                .cover(publishArticleReqVO.getCover())
                .summary(publishArticleReqVO.getSummary())
                .status(publishArticleReqVO.getStatus())
                .sourceType(sourceType)
                .sourceUrl(sourceUrl)
                .authorId(permissionUtil.getCurrentUserId())
                .createBy(permissionUtil.getCurrentUserId())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        this.save(article);

        Long id = article.getId();
        //存储文章内容
        ArticleContentDO articleContent = ArticleContentDO.builder()
                .articleId(id)
                .content(publishArticleReqVO.getContent())
                .build();
        articleContentMapper.insert(articleContent);

        //处理文章关联分类
        //校验分类是否存在
        CategoryDO categoryDO = categoryMapper.selectById(publishArticleReqVO.getCategoryId());
        if (Objects.isNull(categoryDO)) {
            log.warn("===>> 分类不存在，categoryId:{}", publishArticleReqVO.getCategoryId());
            throw new BizException(ResultCodeEnum.CATEGORY_NOT_EXISTED);
        }
        ArticleCategoryRelDO articleCategoryRel = ArticleCategoryRelDO.builder()
                .articleId(id)
                .categoryId(publishArticleReqVO.getCategoryId())
                .build();
        articleCategoryRelMapper.insert(articleCategoryRel);

        //处理文章标签关系
        List<String> tags = publishArticleReqVO.getTags();
        insertTags(id, tags);

        // 发送文章发布事件
        eventPublisher.publishEvent(new PublishArticleEvent(this, id));

        return Result.success();
    }

    /**
     * 识别已有标签和新增标签，批量建立文章与标签的关联。
     *
     * @param articleId 文章ID
     * @param tags 标签ID或新增标签名称列表
     */
    public void insertTags(Long articleId, List<String> tags) {
        //1. 先筛选出存在和不存在的标签
        // 筛选提交的标签（表中不存在的标签）
        List<String> notExistTags = null;
        // 筛选提交的标签（表中已存在的标签）
        List<String> existedTags = null;

        //查询所有标签
        List<TagDO> tagDOS = tagMapper.selectList(null);

        //表里没有数据
        if (CollectionUtils.isEmpty(tagDOS)) {
            notExistTags = tags;
        } else {
            //取出所有的标签id
            List<String> tagIds = tagDOS.stream().map(tag -> String.valueOf(tag.getId())).collect(Collectors.toList());

            //通过标签id筛选出存在的标签
            existedTags = tags.stream().filter(tag -> tagIds.contains(tag)).collect(Collectors.toList());
            //通过标签id筛选出不存在的数据
            notExistTags = tags.stream().filter(tag -> !tagIds.contains(tag)).collect(Collectors.toList());

            // 补充逻辑�?
            // 还有一种可能：按字符串名称提交上来的标签，也有可能是表中已存在的，比如表中已经有了 Java 标签，用户提交了�?java 小写的标签，需要内部装换为 Java 标签
            Map<String, Long> tagNameMap = tagDOS.stream().collect(Collectors.toMap(tagDO -> tagDO.getName().toLowerCase(), TagDO::getId));

            //使用迭代器进行删除操作
            Iterator<String> iterator = notExistTags.iterator();
            while (iterator.hasNext()) {
                String tagName = iterator.next();
                //将名称转换为小写，判断是否存在，若存在则将其从不存在的列表删�?
                if (tagNameMap.containsKey(tagName.toLowerCase())) {
                    iterator.remove();
                    //并将其添加到已存在的列表
                    existedTags.add(String.valueOf(tagNameMap.get(tagName.toLowerCase())));
                }
            }
        }

        //已存在于表中的标签，文章-标签关联关系存入数据库
        if (!CollectionUtils.isEmpty(existedTags)) {
            List<ArticleTagRelDO> articleTagRelDOS = Lists.newArrayList();
            //建立标签文章关联关系
            existedTags.forEach(tag -> {
                ArticleTagRelDO articleTagRelDO = ArticleTagRelDO.builder()
                        .articleId(articleId)
                        .tagId(Long.valueOf(tag))
                        .build();
                articleTagRelDOS.add(articleTagRelDO);
            });
            //批量存入标签�?
            articleTagRelMapper.insertBatchSomeColumn(articleTagRelDOS);
        }

        //不存在的标签，需要先存入标签表，再存入关系表
        if (!CollectionUtils.isEmpty(notExistTags)) {
            // 先将标签入库，拿到对应标签ID 后，再把文章-标签关联关系入库
            List<ArticleTagRelDO> articleTagRelDOS = Lists.newArrayList();
            notExistTags.forEach(tag -> {
                //将新增的标签存入标签表
                TagDO tagDO = TagDO.builder()
                        .name(tag)
                        .createTime(LocalDateTime.now())
                        .updateTime(LocalDateTime.now())
                        .build();
                tagMapper.insert(tagDO);
                //拿到标签ID
                Long id = tagDO.getId();
                //建立文章-标签关联关系
                ArticleTagRelDO articleTagRelDO = ArticleTagRelDO.builder()
                        .articleId(articleId)
                        .tagId(id)
                        .build();
                articleTagRelDOS.add(articleTagRelDO);
            });
            //存入关系表
            articleTagRelMapper.insertBatchSomeColumn(articleTagRelDOS);
        }
    }

    /**
     * 删除文章。
     *
     * @param deleteArticleReqVO 删除文章 VO
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteArticle(DeleteArticleReqVO deleteArticleReqVO) {

        Long id = deleteArticleReqVO.getId();

        // 校验数据归属
        ArticleDO article = articleMapper.selectById(id);
        if (article != null) {
            permissionUtil.checkOwnership(article.getAuthorId());
        }

        //删除文章
        articleMapper.deleteById(id);
        //删除文章内容
        articleContentMapper.deleteByArticleId(id);
        //删除文章标签关系
        articleTagRelMapper.deleteByArticleId(id);
        //删除文章分类关系
        articleCategoryRelMapper.deleteByArticleId(id);

        // 发布文章删除事件
        eventPublisher.publishEvent(new DeleteArticleEvent(this, id));

        return Result.success();
    }

    /**
     * 查询文章列表。
     *
     * @param findArticlePageListReqVO 查询文章分页数据入参 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findArticlePageList(FindArticlePageListReqVO findArticlePageListReqVO) {

        //获取分页参数
        Long size = findArticlePageListReqVO.getSize();
        Long current = findArticlePageListReqVO.getCurrent();
        String title = findArticlePageListReqVO.getTitle();
        LocalDate startDate = findArticlePageListReqVO.getStartDate();
        LocalDate endDate = findArticlePageListReqVO.getEndDate();
        Integer type = findArticlePageListReqVO.getType();
        Integer status = findArticlePageListReqVO.getStatus();

        Page<ArticleDO> pageList = articleMapper.selectPageList(current, size, title, startDate, endDate, type,
                status, findArticlePageListReqVO.getSourceType());
        List<ArticleDO> articleDOList = pageList.getRecords();

        List<FindArticlePageListRspVO> vos = null;

        if (!CollectionUtils.isEmpty(articleDOList)) {
            Set<String> creatorIds = articleDOList.stream()
                    .map(ArticleDO::getCreateBy)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toSet());
            Map<String, SysUserDO> creatorMap = creatorIds.isEmpty() ? Collections.emptyMap()
                    : sysUserMapper.selectBatchIds(creatorIds).stream()
                            .collect(Collectors.toMap(SysUserDO::getUuid, user -> user, (left, right) -> left));
            vos = articleDOList.stream()
                    .sorted(Comparator.comparing(ArticleDO::getWeight).reversed())
                    .sorted(Comparator.comparing(ArticleDO::getStatus))
                    .map(articleDO -> FindArticlePageListRspVO.builder()
                            .id(articleDO.getId())
                            .title(articleDO.getTitle())
                            .sourceType(articleDO.getSourceType())
                            .cover(articleDO.getCover())
                            .creatorNickName(Optional.ofNullable(creatorMap.get(articleDO.getCreateBy()))
                                    .map(SysUserDO::getNickName).orElse(null))
                            .readNum(articleDO.getReadNum())
                            .likeNum(articleDO.getLikeNum())
                            .commentNum(articleDO.getCommentNum())
                            .isTop(articleDO.getWeight() > 0) //判断是否置顶
                            .isPublish(ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode().equals(articleDO.getStatus()))
                            .createTime(articleDO.getCreateTime())
                            .build())
                    .collect(Collectors.toList());
        }

        return PageResult.success(pageList, vos);
    }

    /**
     * 查询文章详情。
     *
     * @param findArticleDetailReqVO 查询文章详情请求参数
     * @return 响应参数工具类
     */
    @Override
    public Result findArticleDetail(FindArticleDetailReqVO findArticleDetailReqVO) {
        //先查询文�?
        Long id = findArticleDetailReqVO.getId();

        ArticleDO articleDO = articleMapper.selectById(id);

        if (Objects.isNull(articleDO)) {
            log.warn("===> 查询文章不存在articleId:{}", id);
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_EXIST);
        }
        permissionUtil.checkOwnership(articleDO.getAuthorId());

        //查询文章内容
        ArticleContentDO articleContentDO = articleContentMapper.selectByArticleId(id);
        //查询文章标签
        List<ArticleTagRelDO> articleTagRelDOList = articleTagRelMapper.selectByArticleId(id);
        //获取标签ID集合
        List<Long> tagIdList = articleTagRelDOList.stream()
                .map(ArticleTagRelDO::getTagId).collect(Collectors.toList());
        //查询文章分类
        ArticleCategoryRelDO categoryRelDO = articleCategoryRelMapper.selectByArticleId(id);

        //封装响应数据
        FindArticleDetailRspVO rspVOBuilder = FindArticleDetailRspVO.builder()
                .id(articleDO.getId())
                .title(articleDO.getTitle())
                .cover(articleDO.getCover())
                .content(articleContentDO.getContent())
                .categoryId(categoryRelDO.getCategoryId())
                .tagIds(tagIdList)
                .summary(articleDO.getSummary())
                .sourceType(articleDO.getSourceType())
                .sourceUrl(articleDO.getSourceUrl())
                .build();

        // 发布文章阅读事件
        eventPublisher.publishEvent(new ReadArticleEvent(this, articleDO.getId(), articleDO.getAuthorId()));

        return Result.success(rspVOBuilder);
    }

    /**
     * 修改文章。
     *
     * @param updateArticleReqVO 更新文章请求参数
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateArticle(UpdateArticleReqVO updateArticleReqVO) {
        //文章id
        Long id = updateArticleReqVO.getId();

        // 校验数据归属
        ArticleDO existingArticle = articleMapper.selectById(id);
        if (existingArticle == null || Boolean.TRUE.equals(existingArticle.getIsDeleted())) {
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_EXIST);
        }
        permissionUtil.checkOwnership(existingArticle.getAuthorId());

        // 旧客户端不传来源类型时保留原值，避免将转载或历史未标注文章覆盖为原创。
        Integer sourceType = updateArticleReqVO.getSourceType() == null
                ? existingArticle.getSourceType() : updateArticleReqVO.getSourceType();
        String sourceUrl = normalizeArticleSource(sourceType, updateArticleReqVO.getSourceType() == null
                ? existingArticle.getSourceUrl() : updateArticleReqVO.getSourceUrl(), updateArticleReqVO.getStatus());

        if (updateArticleReqVO.getSummary() == null || updateArticleReqVO.getSummary().isBlank()){
            updateArticleReqVO.setSummary(deepSeekUtil.tryGenerateSummary(updateArticleReqVO.getContent()).orElse(""));
        }

        //更新文章信息
        ArticleDO articleDO = ArticleDO.builder()
                .id(id)
                .title(updateArticleReqVO.getTitle())
                .cover(updateArticleReqVO.getCover())
                .summary(updateArticleReqVO.getSummary())
                .updateTime(LocalDateTime.now())
                .updateBy(permissionUtil.getCurrentUserId())
                .status(updateArticleReqVO.getStatus())
                .build();
        // 显式设置来源字段，使转载转原创时能够将链接更新为 NULL。
        int update = articleMapper.update(articleDO, Wrappers.<ArticleDO>lambdaUpdate()
                .eq(ArticleDO::getId, id)
                .set(ArticleDO::getSourceType, sourceType)
                .set(ArticleDO::getSourceUrl, sourceUrl));

        if (update == 0) {
            log.warn("===> 更新文章失败,文章不存在articleId:{}", id);
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_EXIST);
        }

        //更新内容
        ArticleContentDO contentDO = ArticleContentDO.builder()
                .articleId(id)
                .content(updateArticleReqVO.getContent())
                .build();
        articleContentMapper.updateByArticleId(contentDO);
        //更新标签
        articleTagRelMapper.deleteByArticleId(id);
        insertTags(id, updateArticleReqVO.getTags());

        //更新分类
        articleCategoryRelMapper.deleteByArticleId(id);
        ArticleCategoryRelDO categoryRelDO = ArticleCategoryRelDO.builder()
                .articleId(id)
                .categoryId(updateArticleReqVO.getCategoryId())
                .build();
        articleCategoryRelMapper.insert(categoryRelDO);

        // 发布文章修改事件
        eventPublisher.publishEvent(new UpdateArticleEvent(this, id));

        return Result.success();
    }

    /**
     * 修改文章置顶。
     *
     * @param updateArticleIsTopReqVO 文章置顶VO
     * @return 响应参数工具类
     */
    @Override
    public Result updateArticleIsTop(UpdateArticleIsTopReqVO updateArticleIsTopReqVO) {
        Long id = updateArticleIsTopReqVO.getId();
        Boolean isTop = updateArticleIsTopReqVO.getIsTop();

        //默认权重
        Integer weight = 0;

        //判断文章是否置顶
        if (isTop) {
            //查询文章最大的置顶数
            ArticleDO articleDO = articleMapper.selectMaxWeight();
            Integer maxWeight = articleDO.getWeight();
            weight = maxWeight + 1;
        }

        //更新文章权重
        articleMapper.updateById(ArticleDO.builder()
                .id(id)
                .weight(weight)
                .build());

        return Result.success();
    }

    /**
     * 创作者文章列表（只查自己的）。
     *
     * @param findArticlePageListReqVO 查询文章分页数据入参 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findMyArticlePageList(FindArticlePageListReqVO findArticlePageListReqVO) {
        //获取分页参数
        Long size = findArticlePageListReqVO.getSize();
        Long current = findArticlePageListReqVO.getCurrent();
        String title = findArticlePageListReqVO.getTitle();
        LocalDate startDate = findArticlePageListReqVO.getStartDate();
        LocalDate endDate = findArticlePageListReqVO.getEndDate();
        Integer type = findArticlePageListReqVO.getType();
        Integer status = findArticlePageListReqVO.getStatus();

        // 构建查询条件，只查自己的文章
        Page<ArticleDO> page = new Page<>(current, size);
        LambdaQueryWrapper<ArticleDO> wrapper = new LambdaQueryWrapper<ArticleDO>()
                .eq(ArticleDO::getAuthorId, permissionUtil.getCurrentUserId())
                .like(StringUtils.isNotBlank(title), ArticleDO::getTitle, title)
                .eq(Objects.nonNull(status), ArticleDO::getStatus, status)
                .eq(Objects.nonNull(findArticlePageListReqVO.getSourceType()), ArticleDO::getSourceType,
                        findArticlePageListReqVO.getSourceType())
                .ge(Objects.nonNull(startDate), ArticleDO::getCreateTime, startDate)
                .le(Objects.nonNull(endDate), ArticleDO::getCreateTime, endDate)
                .orderByDesc(ArticleDO::getWeight)
                .orderByDesc(ArticleDO::getCreateTime);

        Page<ArticleDO> pageList = articleMapper.selectPage(page, wrapper);
        List<ArticleDO> articleDOList = pageList.getRecords();

        List<FindArticlePageListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(articleDOList)) {
            vos = articleDOList.stream()
                    .map(articleDO -> FindArticlePageListRspVO.builder()
                            .id(articleDO.getId())
                            .title(articleDO.getTitle())
                            .sourceType(articleDO.getSourceType())
                            .cover(articleDO.getCover())
                            .readNum(articleDO.getReadNum())
                            .likeNum(articleDO.getLikeNum())
                            .commentNum(articleDO.getCommentNum())
                            .isTop(articleDO.getWeight() > 0)
                            .isPublish(ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode().equals(articleDO.getStatus()))
                            .createTime(articleDO.getCreateTime())
                            .build())
                    .collect(Collectors.toList());
        }

        return PageResult.success(pageList, vos);
    }

    /**
     * 规范化文章来源信息，允许转载草稿暂缺链接，但发布时必须提供有效的原文地址。
     *
     * @param sourceType 文章来源编码，空值表示保留历史未标注状态
     * @param sourceUrl 转载原文链接
     * @param status 文章发布状态编码
     * @return 去除首尾空白的原文链接，原创或未填写链接时返回空值
     */
    private String normalizeArticleSource(Integer sourceType, String sourceUrl, Integer status) {
        if (sourceType == null || ArticleSourceTypeEnum.ORIGINAL.getValue().equals(sourceType)) {
            return null;
        }
        if (!ArticleSourceTypeEnum.REPRINT.getValue().equals(sourceType)) {
            throw articleSourceError("文章来源类型只能为原创或转载");
        }
        String normalizedUrl = sourceUrl == null ? "" : sourceUrl.trim();
        if (normalizedUrl.isEmpty()) {
            if (ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode().equals(status)) {
                throw articleSourceError("发布转载文章必须填写原文链接");
            }
            return null;
        }
        if (normalizedUrl.length() > 2048) {
            throw articleSourceError("原文链接不能超过2048个字符");
        }
        try {
            URI uri = URI.create(normalizedUrl);
            if ((!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null || uri.getRawUserInfo() != null || uri.getPort() > 65535) {
                throw articleSourceError("原文链接必须是有效的 HTTP 或 HTTPS 地址，且不能包含账号密码");
            }
        } catch (IllegalArgumentException exception) {
            throw articleSourceError("原文链接必须是有效的 HTTP 或 HTTPS 地址");
        }
        return normalizedUrl;
    }

    /**
     * 复用参数错误码，为文章来源校验提供明确的业务提示。
     *
     * @param message 文章来源校验失败的具体原因
     * @return 包含参数错误码和具体提示的业务异常
     */
    private BizException articleSourceError(String message) {
        BizException exception = new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        exception.setErrorMessage(message);
        return exception;
    }
}
