package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.ArticleCategoryRelDO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ClassName: ArticleCategoryRelMapper
 * Package: com.terminal.weblog.common.domain.mapper
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-13 21:13
 * @Version 1.0
 */
public interface ArticleCategoryRelMapper extends BaseMapper<ArticleCategoryRelDO> {

    /**
     * 根据文章id删除分类关系。
     *
     * @param id 文章ID
     * @return 受影响记录数
     */
    default int deleteByArticleId(Long id) {
        return delete((Wrappers.<ArticleCategoryRelDO>lambdaQuery())
                .eq(ArticleCategoryRelDO::getArticleId, id));
    }

    /**
     * 根据文章id查询分类关系。
     *
     * @param id 文章ID
     * @return 根据文章id查询分类关系
     */
    default ArticleCategoryRelDO selectByArticleId(Long id) {
        return selectOne((Wrappers.<ArticleCategoryRelDO>lambdaQuery()
                .eq(ArticleCategoryRelDO::getArticleId, id)));
    }

    /**
     * 根据分类 ID 查询
     *
     * @param categoryId
     * @return
     */
    //这里使用limit1，属于SQL性能优化。查到一条数据则证明有关联关系，则不允许删除分类。若不加的话SQL会继续执行，将所有记录查出来
    /**
     * 读取分类下的一条文章关联，供删除分类前检查引用。
     *
     * @param categoryId 分类ID
     * @return 分类下的一条文章关联
     */
    default ArticleCategoryRelDO selectOneByCategoryId(Long categoryId) {
        return selectOne(Wrappers.<ArticleCategoryRelDO>lambdaQuery()
                .eq(ArticleCategoryRelDO::getCategoryId, categoryId)
                .last("LIMIT 1"));
    }

    /**
     * 根据文章 ID 批量查询。
     *
     * @param articleIds 文章ID列表
     * @return 根据文章 ID 批量查询集合
     */
    default List<ArticleCategoryRelDO> selectByArticleIds(List<Long> articleIds) {
        return selectList(Wrappers.<ArticleCategoryRelDO>lambdaQuery()
                .in(ArticleCategoryRelDO::getArticleId, articleIds));
    }

    ;

    /**
     * 根据分类 ID 批量查询。
     *
     * @param categoryId 分类 ID
     * @return 根据分类 ID 批量查询集合
     */
    default List<ArticleCategoryRelDO> selectListByCategoryId(Long categoryId) {
        return selectList(Wrappers.<ArticleCategoryRelDO>lambdaQuery()
                .eq(ArticleCategoryRelDO::getCategoryId, categoryId));
    }

    /**
     * 按分类汇总文章关联数量，供分类统计展示。
     *
     * @return 按分类ID索引的文章关联数量
     */
    default HashMap<Long, Long> selectSumByCategory() {
        List<Map<String, Object>> maps = selectMaps(new QueryWrapper<ArticleCategoryRelDO>()
                .select("category_id", "COUNT(*) AS article_count")
                .groupBy("category_id"));

        HashMap<Long, Long> hashMap = new HashMap<>();
        maps.forEach(map -> {
            Long categoryId = Long.valueOf(map.get("category_id").toString());
            Long articleCount = Long.valueOf(map.get("article_count").toString());
            hashMap.put(categoryId, articleCount);
        });
        return hashMap;
    }
}
