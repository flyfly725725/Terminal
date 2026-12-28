package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.admin.model.vo.interaction.DeleteManageCommentReqVO;
import com.terminal.admin.model.vo.interaction.FindCommentPageListReqVO;
import com.terminal.admin.model.vo.interaction.FindCommentPageListRspVO;
import com.terminal.admin.model.vo.interaction.FindInteractionPageListReqVO;
import com.terminal.admin.model.vo.interaction.FindInteractionPageListRspVO;
import com.terminal.admin.model.vo.interaction.InteractionOverviewRspVO;
import com.terminal.admin.model.vo.interaction.UpdateCommentStatusReqVO;
import com.terminal.admin.service.AdminInteractionService;
import com.terminal.admin.utils.PermissionUtil;
import com.terminal.common.domain.entity.ArticleCommentDO;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.ArticleFavoriteDO;
import com.terminal.common.domain.entity.ArticleLikeDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.ArticleCommentMapper;
import com.terminal.common.domain.mapper.ArticleFavoriteMapper;
import com.terminal.common.domain.mapper.ArticleLikeMapper;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.comment.CommentStatusEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 管理端互动服务实现
 */
@Service
public class AdminInteractionServiceImpl implements AdminInteractionService {

    @Resource
    private ArticleCommentMapper articleCommentMapper;

    @Resource
    private ArticleLikeMapper articleLikeMapper;

    @Resource
    private ArticleFavoriteMapper articleFavoriteMapper;

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private PermissionUtil permissionUtil;

    /**
     * 查询全站评论，允许管理员查看审核和用户信息。
     *
     * @param reqVO 评论管理分页请求
     * @return 评论管理分页响应
     */
    @Override
    public PageResult<FindCommentPageListRspVO> findAdminCommentPageList(FindCommentPageListReqVO reqVO) {
        return findCommentPageList(reqVO, null);
    }

    /**
     * 将评论查询限制在当前创作者的文章范围内。
     *
     * @param reqVO 评论管理分页请求
     * @return 评论管理分页响应
     */
    @Override
    public PageResult<FindCommentPageListRspVO> findCreatorCommentPageList(FindCommentPageListReqVO reqVO) {
        return findCommentPageList(reqVO, permissionUtil.getCurrentUserId());
    }

    /**
     * 查询全站有效点赞记录。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    @Override
    public PageResult<FindInteractionPageListRspVO> findAdminLikePageList(FindInteractionPageListReqVO reqVO) {
        return findLikePageList(reqVO, null);
    }

    /**
     * 查询当前创作者文章下的有效点赞记录。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    @Override
    public PageResult<FindInteractionPageListRspVO> findCreatorLikePageList(FindInteractionPageListReqVO reqVO) {
        return findLikePageList(reqVO, permissionUtil.getCurrentUserId());
    }

    /**
     * 查询全站有效收藏记录。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    @Override
    public PageResult<FindInteractionPageListRspVO> findAdminFavoritePageList(FindInteractionPageListReqVO reqVO) {
        return findFavoritePageList(reqVO, null);
    }

    /**
     * 查询当前创作者文章下的有效收藏记录。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    @Override
    public PageResult<FindInteractionPageListRspVO> findCreatorFavoritePageList(
            FindInteractionPageListReqVO reqVO) {
        return findFavoritePageList(reqVO, permissionUtil.getCurrentUserId());
    }

    /**
     * 汇总全站互动总量和近七日新增量。
     *
     * @return 互动数据概览
     */
    @Override
    public Result<InteractionOverviewRspVO> findAdminOverview() {
        return Result.success(buildOverview(null));
    }

    /**
     * 汇总当前创作者文章的互动总量和近七日新增量。
     *
     * @return 互动数据概览
     */
    @Override
    public Result<InteractionOverviewRspVO> findCreatorOverview() {
        return Result.success(buildOverview(permissionUtil.getCurrentUserId()));
    }

    /**
     * 审核评论状态，并在同一事务内更新可见评论计数。
     *
     * @param reqVO 更新评论状态请求
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateAdminCommentStatus(UpdateCommentStatusReqVO reqVO) {
        updateCommentStatus(reqVO, null);
        return Result.success();
    }

    /**
     * 软删除评论，并在同一事务内更新文章与楼层计数。
     *
     * @param reqVO 管理端删除评论请求
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteAdminComment(DeleteManageCommentReqVO reqVO) {
        ArticleCommentDO comment = findComment(reqVO.getId(), null);
        if (Boolean.TRUE.equals(comment.getIsDeleted())) {
            return Result.success();
        }
        comment.setIsDeleted(true);
        comment.setAuditBy(permissionUtil.getCurrentUserId());
        comment.setAuditTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        articleCommentMapper.updateById(comment);
        if (Objects.equals(comment.getStatus(), CommentStatusEnum.NORMAL.getCode())) {
            articleMapper.decreaseCommentNum(comment.getArticleId(), 1);
            if (comment.getRootId() != null && comment.getRootId() > 0) {
                articleCommentMapper.decreaseReplyNum(comment.getRootId());
            }
        }
        return Result.success();
    }

    /**
     * 按文章和用户条件筛选评论，再批量组装文章与评论人信息。
     *
     * @param reqVO 评论管理分页请求
     * @param authorId 作者UUID，为空值时查询全站
     * @return 评论管理分页响应
     */
    private PageResult<FindCommentPageListRspVO> findCommentPageList(FindCommentPageListReqVO reqVO,
            String authorId) {
        List<Long> articleIds = findArticleIds(authorId, reqVO.getArticleTitle());
        List<String> userUuids = findUserUuids(reqVO.getUserKeyword());
        if (isEmptyScope(articleIds, authorId, reqVO.getArticleTitle())
                || isEmptyUserScope(userUuids, reqVO.getUserKeyword())) {
            return emptyPage(reqVO.getCurrent(), reqVO.getSize());
        }
        Page<ArticleCommentDO> page = articleCommentMapper.selectManagePage(reqVO.getCurrent(), reqVO.getSize(),
                articleIds, userUuids, reqVO.getStatus(), reqVO.getStartDate(), reqVO.getEndDate());
        Map<Long, ArticleDO> articleMap = findArticleMap(page.getRecords().stream()
                .map(ArticleCommentDO::getArticleId).collect(Collectors.toList()));
        Map<String, SysUserDO> userMap = findUserMap(page.getRecords().stream()
                .map(ArticleCommentDO::getUserUuid).collect(Collectors.toList()));
        List<FindCommentPageListRspVO> list = page.getRecords().stream().map(comment -> {
            ArticleDO article = articleMap.get(comment.getArticleId());
            SysUserDO user = userMap.get(comment.getUserUuid());
            return FindCommentPageListRspVO.builder()
                    .id(comment.getId())
                    .articleId(comment.getArticleId())
                    .articleTitle(article == null ? "文章已删除" : article.getTitle())
                    .rootId(comment.getRootId())
                    .parentId(comment.getParentId())
                    .content(comment.getContent())
                    .status(comment.getStatus())
                    .isDeleted(comment.getIsDeleted())
                    .userUuid(comment.getUserUuid())
                    .nickname(user == null ? "用户已删除" : user.getNickName())
                    .avatar(user == null ? null : user.getAvatar())
                    .email(authorId == null && user != null ? user.getEmail() : null)
                    .ipAddress(authorId == null ? comment.getIpAddress() : null)
                    .createTime(comment.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
        return PageResult.success(page, list);
    }

    /**
     * 按文章归属和用户条件筛选点赞，管理员可查看额外用户信息。
     *
     * @param reqVO 互动记录分页请求
     * @param authorId 作者UUID，为空值时查询全站
     * @return 互动记录分页响应
     */
    private PageResult<FindInteractionPageListRspVO> findLikePageList(FindInteractionPageListReqVO reqVO,
            String authorId) {
        List<Long> articleIds = findArticleIds(authorId, reqVO.getArticleTitle());
        List<String> userUuids = findUserUuids(reqVO.getUserKeyword());
        if (isEmptyScope(articleIds, authorId, reqVO.getArticleTitle())
                || isEmptyUserScope(userUuids, reqVO.getUserKeyword())) {
            return emptyPage(reqVO.getCurrent(), reqVO.getSize());
        }
        Page<ArticleLikeDO> page = articleLikeMapper.selectPageList(reqVO.getCurrent(), reqVO.getSize(), articleIds,
                userUuids, reqVO.getStartDate(), reqVO.getEndDate());
        List<FindInteractionPageListRspVO> list = convertInteractionList(page.getRecords().stream()
                .map(item -> new InteractionRow(item.getId(), item.getArticleId(), item.getUserUuid(),
                        item.getCreateTime())).collect(Collectors.toList()), authorId == null);
        return PageResult.success(page, list);
    }

    /**
     * 按文章归属和用户条件筛选收藏，管理员可查看额外用户信息。
     *
     * @param reqVO 互动记录分页请求
     * @param authorId 作者UUID，为空值时查询全站
     * @return 互动记录分页响应
     */
    private PageResult<FindInteractionPageListRspVO> findFavoritePageList(FindInteractionPageListReqVO reqVO,
            String authorId) {
        List<Long> articleIds = findArticleIds(authorId, reqVO.getArticleTitle());
        List<String> userUuids = findUserUuids(reqVO.getUserKeyword());
        if (isEmptyScope(articleIds, authorId, reqVO.getArticleTitle())
                || isEmptyUserScope(userUuids, reqVO.getUserKeyword())) {
            return emptyPage(reqVO.getCurrent(), reqVO.getSize());
        }
        Page<ArticleFavoriteDO> page = articleFavoriteMapper.selectPageList(reqVO.getCurrent(), reqVO.getSize(),
                articleIds, userUuids, reqVO.getStartDate(), reqVO.getEndDate());
        List<FindInteractionPageListRspVO> list = convertInteractionList(page.getRecords().stream()
                .map(item -> new InteractionRow(item.getId(), item.getArticleId(), item.getUserUuid(),
                        item.getCreateTime())).collect(Collectors.toList()), authorId == null);
        return PageResult.success(page, list);
    }

    /**
     * 批量补齐互动关联的文章与用户资料，并按权限控制邮箱展示。
     *
     * @param records 互动记录行，用于统一组装点赞和收藏列表列表
     * @param showSensitive 是否展示用户邮箱
     * @return 互动记录分页响应列表
     */
    private List<FindInteractionPageListRspVO> convertInteractionList(List<InteractionRow> records,
            boolean showSensitive) {
        Map<Long, ArticleDO> articleMap = findArticleMap(records.stream()
                .map(InteractionRow::getArticleId).collect(Collectors.toList()));
        Map<String, SysUserDO> userMap = findUserMap(records.stream()
                .map(InteractionRow::getUserUuid).collect(Collectors.toList()));
        return records.stream().map(item -> {
            ArticleDO article = articleMap.get(item.getArticleId());
            SysUserDO user = userMap.get(item.getUserUuid());
            return FindInteractionPageListRspVO.builder()
                    .id(item.getId())
                    .articleId(item.getArticleId())
                    .articleTitle(article == null ? "文章已删除" : article.getTitle())
                    .userUuid(item.getUserUuid())
                    .nickname(user == null ? "用户已删除" : user.getNickName())
                    .avatar(user == null ? null : user.getAvatar())
                    .email(showSensitive && user != null ? user.getEmail() : null)
                    .createTime(item.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 汇总指定作者或全站的有效互动记录与近七日新增量。
     *
     * @param authorId 作者UUID，为空值时统计全站
     * @return 互动数据概览
     */
    private InteractionOverviewRspVO buildOverview(String authorId) {
        List<Long> articleIds = findArticleIds(authorId, null);
        if (authorId != null && articleIds.isEmpty()) {
            return emptyOverview();
        }
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        Long commentTotal = articleIds == null ? articleCommentMapper.selectNormalCount(null, null)
                : articleMapper.selectBatchIds(articleIds).stream()
                        .map(ArticleDO::getCommentNum).filter(Objects::nonNull).reduce(0L, Long::sum);
        Long likeTotal = articleLikeMapper.selectActiveCount(articleIds, null);
        Long favoriteTotal = articleFavoriteMapper.selectActiveCount(articleIds, null);
        return InteractionOverviewRspVO.builder()
                .commentTotal(commentTotal)
                .likeTotal(likeTotal)
                .favoriteTotal(favoriteTotal)
                .sevenDayCommentCount(articleCommentMapper.selectNormalCount(articleIds, sevenDaysAgo))
                .sevenDayLikeCount(articleLikeMapper.selectActiveCount(articleIds, sevenDaysAgo))
                .sevenDayFavoriteCount(articleFavoriteMapper.selectActiveCount(articleIds, sevenDaysAgo))
                .build();
    }

    /**
     * 切换评论审核状态，按楼层和回复的可见范围调整对应计数。
     *
     * @param reqVO 更新评论状态请求
     * @param authorId 作者UUID，为空值时由管理员管理
     */
    private void updateCommentStatus(UpdateCommentStatusReqVO reqVO, String authorId) {
        if (!CommentStatusEnum.isManageable(reqVO.getStatus())) {
            throw new BizException(ResultCodeEnum.COMMENT_STATUS_NOT_VALID);
        }
        ArticleCommentDO comment = findComment(reqVO.getId(), authorId);
        if (Boolean.TRUE.equals(comment.getIsDeleted()) || Objects.equals(comment.getStatus(), reqVO.getStatus())) {
            return;
        }
        boolean show = Objects.equals(reqVO.getStatus(), CommentStatusEnum.NORMAL.getCode());
        long affectedCount = Objects.equals(comment.getRootId(), 0L)
                ? 1L + defaultCount(comment.getReplyNum()) : 1L;
        if (show && comment.getRootId() != null && comment.getRootId() > 0) {
            ArticleCommentDO root = articleCommentMapper.selectById(comment.getRootId());
            if (root == null || !Objects.equals(root.getStatus(), CommentStatusEnum.NORMAL.getCode())) {
                throw new BizException(ResultCodeEnum.COMMENT_STATUS_NOT_VALID);
            }
            articleCommentMapper.increaseReplyNum(comment.getRootId());
        } else if (!show && comment.getRootId() != null && comment.getRootId() > 0) {
            articleCommentMapper.decreaseReplyNum(comment.getRootId());
        }
        if (show) {
            articleMapper.increaseCommentNum(comment.getArticleId(), affectedCount);
        } else {
            articleMapper.decreaseCommentNum(comment.getArticleId(), affectedCount);
        }
        comment.setStatus(reqVO.getStatus());
        comment.setAuditBy(permissionUtil.getCurrentUserId());
        comment.setAuditTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        articleCommentMapper.updateById(comment);
    }

    /**
     * 查找待管理评论，并在指定作者时核对文章归属。
     *
     * @param commentId 评论ID
     * @param authorId 作者UUID，为空值时不限制作者
     * @return 文章评论实体
     */
    private ArticleCommentDO findComment(Long commentId, String authorId) {
        ArticleCommentDO comment = articleCommentMapper.selectById(commentId);
        if (comment == null) {
            throw new BizException(ResultCodeEnum.COMMENT_NOT_EXIST);
        }
        if (authorId != null) {
            ArticleDO article = articleMapper.selectById(comment.getArticleId());
            if (article == null || !Objects.equals(article.getAuthorId(), authorId)) {
                throw new BizException(ResultCodeEnum.FORBIDDEN);
            }
        }
        return comment;
    }

    /**
     * 按作者和标题收集未删除文章 ID，供互动查询限定范围。
     *
     * @param authorId 作者UUID，为空值时不限制作者
     * @param articleTitle 文章标题关键字
     * @return 匹配的文章ID列表
     */
    private List<Long> findArticleIds(String authorId, String articleTitle) {
        if (authorId == null && !StringUtils.hasText(articleTitle)) {
            return null;
        }
        return articleMapper.selectList(Wrappers.<ArticleDO>lambdaQuery()
                .select(ArticleDO::getId)
                .eq(StringUtils.hasText(authorId), ArticleDO::getAuthorId, authorId)
                .like(StringUtils.hasText(articleTitle), ArticleDO::getTitle, articleTitle)
                .eq(ArticleDO::getIsDeleted, false)).stream()
                .map(ArticleDO::getId)
                .collect(Collectors.toList());
    }

    /**
     * 按昵称或邮箱收集未删除用户 ID，供互动查询筛选。
     *
     * @param keyword 用户关键字
     * @return 匹配的用户UUID列表
     */
    private List<String> findUserUuids(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        return sysUserMapper.selectList(Wrappers.<SysUserDO>lambdaQuery()
                .select(SysUserDO::getUuid)
                .and(wrapper -> wrapper.like(SysUserDO::getNickName, keyword)
                        .or().like(SysUserDO::getEmail, keyword))
                .eq(SysUserDO::getIsDeleted, 0)).stream()
                .map(SysUserDO::getUuid)
                .collect(Collectors.toList());
    }

    /**
     * 批量读取互动关联文章，避免分页结果逐条查库。
     *
     * @param ids 文章ID列表
     * @return 按文章ID索引的文章实体
     */
    private Map<Long, ArticleDO> findArticleMap(List<Long> ids) {
        List<Long> distinctIds = ids.stream().distinct().collect(Collectors.toList());
        if (distinctIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return articleMapper.selectBatchIds(distinctIds).stream()
                .collect(Collectors.toMap(ArticleDO::getId, Function.identity(), (left, right) -> left));
    }

    /**
     * 批量读取互动用户资料，避免分页结果逐条查库。
     *
     * @param ids 用户UUID列表
     * @return 按用户UUID索引的用户实体
     */
    private Map<String, SysUserDO> findUserMap(List<String> ids) {
        List<String> distinctIds = ids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (distinctIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return sysUserMapper.selectBatchIds(distinctIds).stream()
                .collect(Collectors.toMap(SysUserDO::getUuid, Function.identity(), (left, right) -> left));
    }

    /**
     * 判断文章条件是否匹配不到记录，防止空列表被当作全站查询。
     *
     * @param articleIds 匹配的文章ID列表
     * @param authorId 作者UUID
     * @param articleTitle 文章标题关键字
     * @return 是否存在空文章查询范围
     */
    private boolean isEmptyScope(List<Long> articleIds, String authorId, String articleTitle) {
        return articleIds != null && articleIds.isEmpty()
                && (authorId != null || StringUtils.hasText(articleTitle));
    }

    /**
     * 判断用户关键字是否匹配不到记录，防止空列表被当作全员查询。
     *
     * @param userUuids 匹配的用户UUID列表
     * @param keyword 用户关键字
     * @return 是否存在空用户查询范围
     */
    private boolean isEmptyUserScope(List<String> userUuids, String keyword) {
        return userUuids != null && userUuids.isEmpty() && StringUtils.hasText(keyword);
    }

    /**
     * 为无匹配范围的查询返回保持分页参数的空结果。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @param <T> 分页记录类型
     * @return 空分页结果
     */
    private <T> PageResult<T> emptyPage(Long current, Long size) {
        return PageResult.success(0L, current, size, new ArrayList<>());
    }

    /**
     * 为没有文章的创作者返回零值互动统计。
     *
     * @return 零值互动数据概览
     */
    private InteractionOverviewRspVO emptyOverview() {
        return InteractionOverviewRspVO.builder()
                .commentTotal(0L)
                .likeTotal(0L)
                .favoriteTotal(0L)
                .sevenDayCommentCount(0L)
                .sevenDayLikeCount(0L)
                .sevenDayFavoriteCount(0L)
                .build();
    }

    /**
     * 将未初始化的回复计数转换为零，供审核计数使用。
     *
     * @param count 回复计数
     * @return 非空回复计数
     */
    private long defaultCount(Integer count) {
        return count == null ? 0L : count.longValue();
    }

    /**
     * 互动记录行，用于统一组装点赞和收藏列表。
     */
    private static class InteractionRow {

        private final Long id;
        private final Long articleId;
        private final String userUuid;
        private final LocalDateTime createTime;

        private InteractionRow(Long id, Long articleId, String userUuid, LocalDateTime createTime) {
            this.id = id;
            this.articleId = articleId;
            this.userUuid = userUuid;
            this.createTime = createTime;
        }

        /**
         * 提供原始互动记录 ID，供管理列表回填。
         *
         * @return 互动记录ID
         */
        public Long getId() {
            return id;
        }

        /**
         * 提供互动所属文章 ID，供批量查询文章信息。
         *
         * @return 文章ID
         */
        public Long getArticleId() {
            return articleId;
        }

        /**
         * 提供互动用户 ID，供批量查询用户资料。
         *
         * @return 用户UUID
         */
        public String getUserUuid() {
            return userUuid;
        }

        /**
         * 提供互动创建时间，供管理列表展示。
         *
         * @return 创建时间
         */
        public LocalDateTime getCreateTime() {
            return createTime;
        }
    }
}
