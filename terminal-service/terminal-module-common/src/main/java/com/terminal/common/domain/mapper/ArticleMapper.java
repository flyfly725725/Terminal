package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.ArticlePublishCountDO;
import com.terminal.common.enums.article.ArticleStatusEnum;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ClassName: ArticleMapper
 * Package: com.terminal.weblog.common.domain.mapper
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-13 21:11
 * @Version 1.0
 */

public interface ArticleMapper extends BaseMapper<ArticleDO> {

    /**
     * 查询文章分页数据。
     *
     * @param current 当前页数
     * @param size 分页大小
     * @param title 标题
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param type 类型编码
     * @param status 状态编码
     * @return 文章实体类分页结果
     */
    default Page<ArticleDO> selectPageList(Long current, Long size, String title, LocalDate startDate, LocalDate endDate, Integer type, Integer status) {
        return selectPageList(current, size, title, startDate, endDate, type, status, null);
    }

    /**
     * 按标题、日期、发布状态和文章来源筛选文章，先过滤再分页。
     *
     * @param current 当前页数
     * @param size 分页大小
     * @param title 文章标题关键词
     * @param startDate 发布起始日期
     * @param endDate 发布结束日期
     * @param type 原有知识库类型参数，保持现有查询行为
     * @param status 发布状态编码
     * @param sourceType 文章来源编码，为空时不筛选
     * @return 符合筛选条件的文章实体类分页结果
     */
    default Page<ArticleDO> selectPageList(Long current, Long size, String title, LocalDate startDate,
            LocalDate endDate, Integer type, Integer status, Integer sourceType) {
        // 分页对象(查询第几页、每页多少数)
        Page<ArticleDO> page = new Page<>(current, size);

        // 构建查询条件
        LambdaQueryWrapper<ArticleDO> wrapper = Wrappers.<ArticleDO>lambdaQuery()
                .like(StringUtils.isNotBlank(title), ArticleDO::getTitle, title)
                .eq(Objects.nonNull(status), ArticleDO::getStatus, status)
                .eq(Objects.nonNull(sourceType), ArticleDO::getSourceType, sourceType)
                .ge(Objects.nonNull(startDate), ArticleDO::getCreateTime, startDate)
                .le(Objects.nonNull(endDate), ArticleDO::getCreateTime, endDate)
                .ge(ArticleDO::getId, 0)
                .orderByDesc(ArticleDO::getWeight) //按照权重排序
                .orderByDesc(ArticleDO::getCreateTime);

        return selectPage(page, wrapper);
    }

    /**
     * 按首页顺序分页读取符合公开展示条件的文章。
     *
     * @param current 当前页数
     * @param size 分页大小
     * @return 首页公开文章分页结果
     */
    default Page<ArticleDO> selectPublishedArticlePage(Long current, Long size) {
        return selectPage(new Page<>(current, size), publishedArticleQuery()
                .orderByDesc(ArticleDO::getWeight)
                .orderByDesc(ArticleDO::getCreateTime));
    }

    /**
     * 仅读取首页公开文章的主键，供随机漫步在服务层抽取。
     *
     * @return 已发布且未删除的首页文章 ID 列表
     */
    default List<Long> selectPublishedArticleIds() {
        List<Object> rawIds = selectObjs(publishedArticleQuery().select(ArticleDO::getId));
        return rawIds.stream()
                .filter(Objects::nonNull)
                .map(id -> id instanceof Number ? ((Number) id).longValue() : Long.valueOf(id.toString()))
                .collect(Collectors.toList());
    }

    /**
     * 统一首页与随机漫步的公开条件，排除负数 ID 的站点独立页面。
     *
     * @return 已发布且未删除的首页文章查询条件
     */
    private static LambdaQueryWrapper<ArticleDO> publishedArticleQuery() {
        return Wrappers.<ArticleDO>lambdaQuery()
                .eq(ArticleDO::getStatus, ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode())
                .eq(ArticleDO::getIsDeleted, false)
                .ge(ArticleDO::getId, 0);
    }

    /**
     * 查询所有文章列表。
     *
     * @return 文章实体类列表
     */
    default List<ArticleDO> selectAllArticleList() {
        return selectList(Wrappers.<ArticleDO>lambdaQuery()
                .eq(ArticleDO::getIsDeleted, false));
    }

    /**
     * 查询文章分页数据。
     *
     * @param current 当前页数
     * @param size 分页大小
     * @param articleIds 文章ids
     * @return 文章实体类分页结果
     */
    default Page<ArticleDO> selectPageListByArticleIds(Long current, Long size, List<Long> articleIds) {
        Page<ArticleDO> page = new Page<>(current, size);
        return selectPage(page, Wrappers.<ArticleDO>lambdaQuery()
                .in(ArticleDO::getId, articleIds)
                .orderByDesc(ArticleDO::getCreateTime));
    }

    /**
     * 按文章ID读取相邻的上一篇文章。
     *
     * @param articleId 文章ID
     * @return 文章实体类
     */
    default ArticleDO selectPreArticle(Long articleId) {
        return selectOne(Wrappers.<ArticleDO>lambdaQuery()
                .orderByAsc(ArticleDO::getId) // 按文�?ID 升序排列
                .gt(ArticleDO::getId, articleId) // 查询比当前文�?ID 大的
                .last("limit 1")); // 第一条记录即为上一篇文�?
    }

    /**
     * 按文章ID读取相邻的下一篇文章。
     *
     * @param articleId 文章ID
     * @return 文章实体类
     */
    default ArticleDO selectNextArticle(Long articleId) {
        return selectOne(Wrappers.<ArticleDO>lambdaQuery()
                .orderByDesc(ArticleDO::getId) // 按文�?ID 倒序排列
                .lt(ArticleDO::getId, articleId) // 查询比当前文�?ID 小的
                .last("limit 1")); // 第一条记录即为下一篇文�?
    }

    /**
     * 累加文章阅读次数，供阅读事件订阅处理使用。
     *
     * @param articleId 文章ID
     * @return 受影响记录数
     */
    default int increaseReadNum(Long articleId) {
        // 执行 SQL : UPDATE t_article SET read_num = read_num + 1 WHERE (id = XX)
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("read_num = read_num + 1")
                .eq(ArticleDO::getId, articleId));
    }

    /**
     * 评论发布或重新显示后，批量增加文章可见评论数。
     *
     * @param articleId 文章ID
     * @param count 增加的评论数
     * @return 更新记录数
     */
    default int increaseCommentNum(Long articleId, long count) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("comment_num = comment_num + " + count)
                .eq(ArticleDO::getId, articleId));
    }

    /**
     * 评论删除或隐藏后，扣减文章可见评论数且不低于零。
     *
     * @param articleId 文章ID
     * @param count 扣减的评论数
     * @return 更新记录数
     */
    default int decreaseCommentNum(Long articleId, long count) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("comment_num = GREATEST(comment_num - " + count + ", 0)")
                .eq(ArticleDO::getId, articleId));
    }

    /**
     * 点赞生效后增加文章点赞数。
     *
     * @param articleId 文章ID
     * @return 更新记录数
     */
    default int increaseLikeNum(Long articleId) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("like_num = like_num + 1")
                .eq(ArticleDO::getId, articleId));
    }

    /**
     * 点赞取消后扣减文章点赞数且不低于零。
     *
     * @param articleId 文章ID
     * @return 更新记录数
     */
    default int decreaseLikeNum(Long articleId) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("like_num = GREATEST(like_num - 1, 0)")
                .eq(ArticleDO::getId, articleId));
    }

    /**
     * 收藏生效后增加文章收藏数。
     *
     * @param articleId 文章ID
     * @return 更新记录数
     */
    default int increaseFavoriteNum(Long articleId) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("favorite_num = favorite_num + 1")
                .eq(ArticleDO::getId, articleId));
    }

    /**
     * 收藏取消后扣减文章收藏数且不低于零。
     *
     * @param articleId 文章ID
     * @return 更新记录数
     */
    default int decreaseFavoriteNum(Long articleId) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("favorite_num = GREATEST(favorite_num - 1, 0)")
                .eq(ArticleDO::getId, articleId));
    }

    /**
     * 读取各文章的阅读次数，供全站访问量汇总。
     *
     * @return 文章实体类列表
     */
    default List<ArticleDO> selectAllReadNum() {
        // 设置仅查�?read_num 字段
        return selectList(Wrappers.<ArticleDO>lambdaQuery()
                .select(ArticleDO::getReadNum));
    }

    /**
     * 汇总指定作者未删除文章的浏览量，空结果返回零。
     *
     * @param authorId 作者UUID
     * @return 作者未删除文章的浏览量总和
     */
    @Select("SELECT COALESCE(SUM(read_num), 0) FROM t_article WHERE author_id = #{authorId} AND is_deleted = 0")
    Long selectTotalReadNumByAuthorId(@Param("authorId") String authorId);

    /**
     * 按创建日期统计指定作者在区间内仍处于发布状态的文章。
     *
     * @param authorId 作者UUID
     * @param status 状态编码
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 按创建日期统计指定作者在区间内仍处于发布状态的文章集合
     */
    @Select("SELECT DATE(create_time) AS date, COUNT(*) AS count FROM t_article " +
            "WHERE author_id = #{authorId} AND is_deleted = 0 AND status = #{status} " +
            "AND create_time >= #{startDate} AND create_time < #{endDate} " +
            "GROUP BY DATE(create_time)")
    List<ArticlePublishCountDO> selectAuthorPublishCountByDate(@Param("authorId") String authorId,
            @Param("status") Integer status, @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * 按创建日期分组统计区间内的文章数量。
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 按创建日期分组统计区间内的文章数量集合
     */
    @Select("SELECT DATE(create_time) AS date, COUNT(*) AS count FROM t_article \n" +
            "WHERE create_time >= #{startDate} AND create_time < #{endDate} \n" +
            "GROUP BY DATE(create_time) \n")
    List<ArticlePublishCountDO> selectDateArticlePublishCount(LocalDate startDate, LocalDate endDate);

    /**
     * 读取权重最高的文章，供文章置顶时确定新权重。
     *
     * @return 文章实体类
     */
    default ArticleDO selectMaxWeight() {
        return selectOne(Wrappers.<ArticleDO>lambdaQuery()
                .orderByDesc(ArticleDO::getWeight)
                .last("limit 1"));
    }

    ;

    /**
     * 按文章ID列表批量更新文章字段。
     *
     * @param articleDO 文章实体类
     * @param ids ID列表
     * @return 受影响记录数
     */
    default int updateByIds(ArticleDO articleDO, List<Long> ids) {
        return update(articleDO, Wrappers.<ArticleDO>lambdaUpdate().in(ArticleDO::getId, ids));
    }

    /**
     * 读取指定作者尚未删除的全部文章。
     *
     * @param authorId 作者UUID
     * @return 文章实体类列表
     */
    default List<ArticleDO> selectAllArticleListByUserId(String authorId) {
        return selectList(Wrappers.<ArticleDO>lambdaQuery()
                .eq(ArticleDO::getAuthorId, authorId)
                .eq(ArticleDO::getIsDeleted, false));
    }
}
