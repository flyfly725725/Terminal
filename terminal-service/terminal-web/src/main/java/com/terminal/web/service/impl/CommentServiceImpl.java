package com.terminal.web.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ArticleCommentDO;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.ArticleCommentMapper;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.service.MessageWriteService;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.common.enums.auth.StateEnum;
import com.terminal.common.enums.comment.CommentStatusEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.IpUtil;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.comment.AddCommentReqVO;
import com.terminal.web.model.vo.comment.DeleteCommentReqVO;
import com.terminal.web.model.vo.comment.CommentLocationReqVO;
import com.terminal.web.model.vo.comment.CommentLocationRspVO;
import com.terminal.web.model.vo.comment.FindCommentPageListReqVO;
import com.terminal.web.model.vo.comment.FindCommentPageListRspVO;
import com.terminal.web.model.vo.comment.FindCommentReplyPageListReqVO;
import com.terminal.web.service.CommentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 前台评论服务实现
 */
@Service
public class CommentServiceImpl implements CommentService {

    @Resource
    private ArticleCommentMapper articleCommentMapper;

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private MessageWriteService messageWriteService;

    @Resource
    private HttpServletRequest request;

    /**
     * 按公开列表相同的过滤与排序计算评论页码，不暴露隐藏评论的位置。
     *
     * @param reqVO 通知目标评论定位请求
     * @return 根评论和回复所在页
     */
    @Override
    public Result<CommentLocationRspVO> findCommentLocation(CommentLocationReqVO reqVO) {
        validateArticle(reqVO.getArticleId());
        ArticleCommentDO target = articleCommentMapper.selectById(reqVO.getCommentId());
        if (target == null || !Objects.equals(target.getArticleId(), reqVO.getArticleId())
                || Boolean.TRUE.equals(target.getIsDeleted())
                || !Objects.equals(target.getStatus(), CommentStatusEnum.NORMAL.getCode())) {
            throw new BizException(ResultCodeEnum.COMMENT_NOT_EXIST);
        }
        boolean reply = target.getRootId() != null && target.getRootId() > 0;
        ArticleCommentDO root = reply ? articleCommentMapper.selectById(target.getRootId()) : target;
        if (root == null || !Objects.equals(root.getStatus(), CommentStatusEnum.NORMAL.getCode())
                || (Boolean.TRUE.equals(root.getIsDeleted()) && (root.getReplyNum() == null
                || root.getReplyNum() <= 0))) throw new BizException(ResultCodeEnum.COMMENT_NOT_EXIST);
        Long precedingRoots = articleCommentMapper.selectCount(Wrappers.<ArticleCommentDO>lambdaQuery()
                .eq(ArticleCommentDO::getArticleId, reqVO.getArticleId())
                .eq(ArticleCommentDO::getRootId, 0L)
                .eq(ArticleCommentDO::getStatus, CommentStatusEnum.NORMAL.getCode())
                .and(w -> w.eq(ArticleCommentDO::getIsDeleted, false).or().gt(ArticleCommentDO::getReplyNum, 0))
                .and(w -> w.gt(ArticleCommentDO::getCreateTime, root.getCreateTime())
                        .or().eq(ArticleCommentDO::getCreateTime, root.getCreateTime())
                        .gt(ArticleCommentDO::getId, root.getId())));
        Long replyPage = null;
        if (reply) {
            Long precedingReplies = articleCommentMapper.selectCount(Wrappers.<ArticleCommentDO>lambdaQuery()
                    .eq(ArticleCommentDO::getRootId, root.getId())
                    .eq(ArticleCommentDO::getStatus, CommentStatusEnum.NORMAL.getCode())
                    .eq(ArticleCommentDO::getIsDeleted, false)
                    .and(w -> w.lt(ArticleCommentDO::getCreateTime, target.getCreateTime())
                            .or().eq(ArticleCommentDO::getCreateTime, target.getCreateTime())
                            .lt(ArticleCommentDO::getId, target.getId())));
            replyPage = precedingReplies / 10 + 1;
        }
        return Result.success(CommentLocationRspVO.builder().rootCommentId(root.getId())
                .rootPage(precedingRoots / 10 + 1).replyPage(replyPage).build());
    }

    /**
     * 查询文章可展示的顶级评论，保留仍有回复的已删除楼层。
     *
     * @param reqVO 评论分页请求
     * @return 评论分页响应
     */
    @Override
    public PageResult<FindCommentPageListRspVO> findCommentPageList(FindCommentPageListReqVO reqVO) {
        validateArticle(reqVO.getArticleId());
        Page<ArticleCommentDO> page = articleCommentMapper.selectRootPage(
                reqVO.getCurrent(), reqVO.getSize(), reqVO.getArticleId());
        return PageResult.success(page, convertComments(page.getRecords()));
    }

    /**
     * 校验楼层所属文章后，分页查询其中未删除且正常的回复。
     *
     * @param reqVO 评论回复分页请求
     * @return 评论分页响应
     */
    @Override
    public PageResult<FindCommentPageListRspVO> findCommentReplyPageList(FindCommentReplyPageListReqVO reqVO) {
        ArticleCommentDO root = articleCommentMapper.selectById(reqVO.getRootId());
        if (root == null || !Objects.equals(root.getRootId(), 0L)
                || !Objects.equals(root.getStatus(), CommentStatusEnum.NORMAL.getCode())) {
            throw new BizException(ResultCodeEnum.COMMENT_NOT_EXIST);
        }
        validateArticle(root.getArticleId());
        Page<ArticleCommentDO> page = articleCommentMapper.selectReplyPage(
                reqVO.getCurrent(), reqVO.getSize(), reqVO.getRootId());
        return PageResult.success(page, convertComments(page.getRecords()));
    }

    /**
     * 新增评论或回复，同步文章和楼层计数，并通知相关用户。
     *
     * @param reqVO 新增评论请求
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> addComment(AddCommentReqVO reqVO) {
        validateArticle(reqVO.getArticleId());
        String userUuid = getNormalUserUuid();
        String content = reqVO.getContent().trim();
        if (content.isEmpty()) {
            throw new BizException(ResultCodeEnum.COMMENT_CONTENT_EMPTY);
        }

        Long rootId = 0L;
        Long parentId = 0L;
        String replyUserUuid = null;
        ArticleCommentDO parent = null;
        if (reqVO.getParentId() != null && reqVO.getParentId() > 0) {
            parent = articleCommentMapper.selectById(reqVO.getParentId());
            validateReplyParent(parent, reqVO.getArticleId());
            parentId = parent.getId();
            rootId = Objects.equals(parent.getRootId(), 0L) ? parent.getId() : parent.getRootId();
            replyUserUuid = parent.getUserUuid();
        }

        LocalDateTime now = LocalDateTime.now();
        ArticleCommentDO comment = ArticleCommentDO.builder()
                .articleId(reqVO.getArticleId())
                .userUuid(userUuid)
                .rootId(rootId)
                .parentId(parentId)
                .replyUserUuid(replyUserUuid)
                .content(content)
                .status(CommentStatusEnum.NORMAL.getCode())
                .replyNum(0)
                .ipAddress(IpUtil.getIpAddress(request))
                .createTime(now)
                .updateTime(now)
                .isDeleted(false)
                .build();
        articleCommentMapper.insert(comment);
        if (rootId > 0) {
            articleCommentMapper.increaseReplyNum(rootId);
        }
        articleMapper.increaseCommentNum(reqVO.getArticleId(), 1);
        messageWriteService.createComment(articleMapper.selectById(reqVO.getArticleId()), comment);
        return Result.success();
    }

    /**
     * 软删除当前用户的评论，同步扣减正常评论及回复计数。
     *
     * @param reqVO 删除评论请求
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteComment(DeleteCommentReqVO reqVO) {
        ArticleCommentDO comment = articleCommentMapper.selectById(reqVO.getId());
        if (comment == null) {
            throw new BizException(ResultCodeEnum.COMMENT_NOT_EXIST);
        }
        String userUuid = StpUtil.getLoginIdAsString();
        if (!Objects.equals(comment.getUserUuid(), userUuid)) {
            throw new BizException(ResultCodeEnum.FORBIDDEN);
        }
        if (Boolean.TRUE.equals(comment.getIsDeleted())) {
            return Result.success();
        }

        comment.setIsDeleted(true);
        comment.setUpdateTime(LocalDateTime.now());
        articleCommentMapper.updateById(comment);
        if (comment.getRootId() != null && comment.getRootId() > 0
                && Objects.equals(comment.getStatus(), CommentStatusEnum.NORMAL.getCode())) {
            articleCommentMapper.decreaseReplyNum(comment.getRootId());
        }
        if (Objects.equals(comment.getStatus(), CommentStatusEnum.NORMAL.getCode())) {
            articleMapper.decreaseCommentNum(comment.getArticleId(), 1);
        }
        return Result.success();
    }

    /**
     * 批量补充评论用户信息，并隐藏已删除评论的正文和身份信息。
     *
     * @param comments 文章评论实体列表
     * @return 评论分页响应列表
     */
    private List<FindCommentPageListRspVO> convertComments(List<ArticleCommentDO> comments) {
        if (CollectionUtils.isEmpty(comments)) {
            return new ArrayList<>();
        }
        List<String> userUuids = comments.stream()
                .flatMap(comment -> java.util.stream.Stream.of(comment.getUserUuid(), comment.getReplyUserUuid()))
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysUserDO> userMap = new HashMap<>();
        if (!userUuids.isEmpty()) {
            userMap = sysUserMapper.selectBatchIds(userUuids).stream()
                    .collect(Collectors.toMap(SysUserDO::getUuid, user -> user, (left, right) -> left));
        }

        String currentUserUuid = StpUtil.isLogin() ? StpUtil.getLoginIdAsString() : null;
        Map<String, SysUserDO> finalUserMap = userMap;
        return comments.stream().map(comment -> {
            boolean deleted = Boolean.TRUE.equals(comment.getIsDeleted());
            SysUserDO user = finalUserMap.get(comment.getUserUuid());
            SysUserDO replyUser = finalUserMap.get(comment.getReplyUserUuid());
            return FindCommentPageListRspVO.builder()
                    .id(comment.getId())
                    .articleId(comment.getArticleId())
                    .rootId(comment.getRootId())
                    .parentId(comment.getParentId())
                    .content(deleted ? null : comment.getContent())
                    .nickname(deleted ? "已删除评论" : user == null ? "匿名用户" : user.getNickName())
                    .avatar(deleted || user == null ? null : user.getAvatar())
                    .replyNickname(replyUser == null ? null : replyUser.getNickName())
                    .replyNum(comment.getReplyNum())
                    .isMine(!deleted && Objects.equals(currentUserUuid, comment.getUserUuid()))
                    .isDeleted(deleted)
                    .createTime(comment.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 校验评论所属文章的访问权限，草稿仅向管理员或创作者本人开放。
     *
     * @param articleId 文章ID
     */
    private void validateArticle(Long articleId) {
        ArticleDO article = articleMapper.selectById(articleId);
        if (article == null || Boolean.TRUE.equals(article.getIsDeleted())) {
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_AVAILABLE);
        }
        boolean canAccessDraft = Objects.equals(article.getStatus(), ArticleStatusEnum.ARTICLE_STATUS_DRAFT.getCode())
                && StpUtil.isLogin()
                && (StpUtil.hasRole("ADMIN") || (StpUtil.hasRole("CREATOR")
                && Objects.equals(article.getAuthorId(), StpUtil.getLoginIdAsString())));
        if (!Objects.equals(article.getStatus(), ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode())
                && !canAccessDraft) {
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_AVAILABLE);
        }
    }

    /**
     * 获取当前登录用户，并拒绝冻结或已删除的账号发表评论。
     *
     * @return 当前登录用户UUID
     */
    private String getNormalUserUuid() {
        String userUuid = StpUtil.getLoginIdAsString();
        SysUserDO user = sysUserMapper.selectById(userUuid);
        if (user == null || !Objects.equals(user.getState(), StateEnum.NORMAL.getCode())
                || Objects.equals(user.getIsDeleted(), 1)) {
            throw new BizException(ResultCodeEnum.USER_FREEZE);
        }
        return userUuid;
    }

    /**
     * 确认回复目标属于当前文章且仍可见，避免挂到失效楼层。
     *
     * @param parent 文章评论实体
     * @param articleId 文章ID
     */
    private void validateReplyParent(ArticleCommentDO parent, Long articleId) {
        if (parent == null || !Objects.equals(parent.getArticleId(), articleId)
                || Boolean.TRUE.equals(parent.getIsDeleted())
                || !Objects.equals(parent.getStatus(), CommentStatusEnum.NORMAL.getCode())) {
            throw new BizException(ResultCodeEnum.COMMENT_NOT_EXIST);
        }
        Long rootId = Objects.equals(parent.getRootId(), 0L) ? parent.getId() : parent.getRootId();
        ArticleCommentDO root = articleCommentMapper.selectById(rootId);
        if (root == null || !Objects.equals(root.getStatus(), CommentStatusEnum.NORMAL.getCode())) {
            throw new BizException(ResultCodeEnum.COMMENT_NOT_EXIST);
        }
    }
}
