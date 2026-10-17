package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.ArticlePublishCountDO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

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
     * 查询文章分页数据
     *
     * @param size      分页大小
     * @param current   当前页数
     * @param title     标题
     * @param startDate 开始时间
     * @param endDate   结束时间
     * @return
     */
    default Page<ArticleDO> selectPageList(Long current, Long size, String title, LocalDate startDate, LocalDate endDate, Integer type, Integer status) {
        // 分页对象(查询第几页、每页多少数)
        Page<ArticleDO> page = new Page<>(current, size);

        // 构建查询条件
        LambdaQueryWrapper<ArticleDO> wrapper = Wrappers.<ArticleDO>lambdaQuery()
                .like(StringUtils.isNotBlank(title), ArticleDO::getTitle, title)
                .eq(Objects.nonNull(status), ArticleDO::getStatus, status)
                .ge(Objects.nonNull(startDate), ArticleDO::getCreateTime, startDate)
                .le(Objects.nonNull(endDate), ArticleDO::getCreateTime, endDate)
                .ge(ArticleDO::getId, 0)
                .orderByDesc(ArticleDO::getWeight) //按照权重排序
                .orderByDesc(ArticleDO::getCreateTime);

        return selectPage(page, wrapper);
    }

    /**
     * 查询所有文章列表
     *
     * @return R
     */
    default List<ArticleDO> selectAllArticleList() {
        return selectList(Wrappers.<ArticleDO>lambdaQuery()
                .eq(ArticleDO::getIsDeleted, false));
    }

    /**
     * 查询文章分页数据
     *
     * @param current    当前页数
     * @param size       分页大小
     * @param articleIds 文章ids
     * @return R
     */
    default Page<ArticleDO> selectPageListByArticleIds(Long current, Long size, List<Long> articleIds) {
        Page<ArticleDO> page = new Page<>(current, size);
        return selectPage(page, Wrappers.<ArticleDO>lambdaQuery()
                .in(ArticleDO::getId, articleIds)
                .orderByDesc(ArticleDO::getCreateTime));
    }

    /**
     * 查询上一篇文�?
     *
     * @param articleId
     * @return
     */
    default ArticleDO selectPreArticle(Long articleId) {
        return selectOne(Wrappers.<ArticleDO>lambdaQuery()
                .orderByAsc(ArticleDO::getId) // 按文�?ID 升序排列
                .gt(ArticleDO::getId, articleId) // 查询比当前文�?ID 大的
                .last("limit 1")); // 第一条记录即为上一篇文�?
    }

    /**
     * 查询下一篇文�?
     *
     * @param articleId 文章ID
     * @return
     */
    default ArticleDO selectNextArticle(Long articleId) {
        return selectOne(Wrappers.<ArticleDO>lambdaQuery()
                .orderByDesc(ArticleDO::getId) // 按文�?ID 倒序排列
                .lt(ArticleDO::getId, articleId) // 查询比当前文�?ID 小的
                .last("limit 1")); // 第一条记录即为下一篇文�?
    }

    /**
     * 阅读�?1
     *
     * @param articleId
     * @return
     */
    default int increaseReadNum(Long articleId) {
        // 执行 SQL : UPDATE t_article SET read_num = read_num + 1 WHERE (id = XX)
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("read_num = read_num + 1")
                .eq(ArticleDO::getId, articleId));
    }

    default int increaseCommentNum(Long articleId, long count) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("comment_num = comment_num + " + count)
                .eq(ArticleDO::getId, articleId));
    }

    default int decreaseCommentNum(Long articleId, long count) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("comment_num = GREATEST(comment_num - " + count + ", 0)")
                .eq(ArticleDO::getId, articleId));
    }

    default int increaseLikeNum(Long articleId) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("like_num = like_num + 1")
                .eq(ArticleDO::getId, articleId));
    }

    default int decreaseLikeNum(Long articleId) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("like_num = GREATEST(like_num - 1, 0)")
                .eq(ArticleDO::getId, articleId));
    }

    default int increaseFavoriteNum(Long articleId) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("favorite_num = favorite_num + 1")
                .eq(ArticleDO::getId, articleId));
    }

    default int decreaseFavoriteNum(Long articleId) {
        return update(null, Wrappers.<ArticleDO>lambdaUpdate()
                .setSql("favorite_num = GREATEST(favorite_num - 1, 0)")
                .eq(ArticleDO::getId, articleId));
    }

    /**
     * 查询所有记录的阅读�?
     *
     * @return
     */
    default List<ArticleDO> selectAllReadNum() {
        // 设置仅查�?read_num 字段
        return selectList(Wrappers.<ArticleDO>lambdaQuery()
                .select(ArticleDO::getReadNum));
    }

    /**
     * 汇总指定作者未删除文章的浏览量，空结果返回零。
     */
    @Select("SELECT COALESCE(SUM(read_num), 0) FROM t_article WHERE author_id = #{authorId} AND is_deleted = 0")
    Long selectTotalReadNumByAuthorId(@Param("authorId") String authorId);

    /**
     * 按创建日期统计指定作者在区间内仍处于发布状态的文章。
     */
    @Select("SELECT DATE(create_time) AS date, COUNT(*) AS count FROM t_article " +
            "WHERE author_id = #{authorId} AND is_deleted = 0 AND status = #{status} " +
            "AND create_time >= #{startDate} AND create_time < #{endDate} " +
            "GROUP BY DATE(create_time)")
    List<ArticlePublishCountDO> selectAuthorPublishCountByDate(@Param("authorId") String authorId,
            @Param("status") Integer status, @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * 按日分组，并统计每日发布的文章数�?
     *
     * @param startDate
     * @param endDate
     * @return
     */
    @Select("SELECT DATE(create_time) AS date, COUNT(*) AS count FROM t_article \n" +
            "WHERE create_time >= #{startDate} AND create_time < #{endDate} \n" +
            "GROUP BY DATE(create_time) \n")
    List<ArticlePublishCountDO> selectDateArticlePublishCount(LocalDate startDate, LocalDate endDate);

    default ArticleDO selectMaxWeight() {
        return selectOne(Wrappers.<ArticleDO>lambdaQuery()
                .orderByDesc(ArticleDO::getWeight)
                .last("limit 1"));
    }

    ;

    /**
     * 根据ids批量更新
     *
     * @param articleDO
     * @param ids
     * @return
     */
    default int updateByIds(ArticleDO articleDO, List<Long> ids) {
        return update(articleDO, Wrappers.<ArticleDO>lambdaUpdate().in(ArticleDO::getId, ids));
    }

    /**
     * 查询所有指定Id所有文章
     *
     * @return R
     */
    default List<ArticleDO> selectAllArticleListByUserId(String authorId) {
        return selectList(Wrappers.<ArticleDO>lambdaQuery()
                .eq(ArticleDO::getAuthorId, authorId)
                .eq(ArticleDO::getIsDeleted, false));
    }
}
