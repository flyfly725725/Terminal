package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.WikiCatalogDO;
import com.terminal.common.enums.wiki.WikiCatalogLevelEnum;

import java.util.List;

/**
 * ClassName: WikiCatalogMapper
 * Package: com.terminal.common.domain.mapper
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-16 10:51
 * @Version 1.0
 */
public interface WikiCatalogMapper extends BaseMapper<WikiCatalogDO> {

    /**
     * 查询指定知识库的所有目录。
     *
     * @param wikiId 知识库ID
     * @return 指定知识库的所有目录集合
     */
    default List<WikiCatalogDO> selectByWikiId(Long wikiId) {
        return selectList(Wrappers.<WikiCatalogDO>lambdaQuery().eq(WikiCatalogDO::getWikiId, wikiId));
    }

    /**
     * 删除指定知识库的所有目录。
     *
     * @param wikiId 知识库ID
     * @return 受影响记录数
     */
    default int deleteByWikiId(Long wikiId) {
        return delete(Wrappers.<WikiCatalogDO>lambdaQuery().eq(WikiCatalogDO::getWikiId, wikiId));
    }

    /**
     * 查询指定知识库目录的第一篇文章。
     *
     * @param wikiId 知识库id
     * @return 指定知识库目录的第一篇文章
     */
    default WikiCatalogDO selectFirstArticleId(Long wikiId) {
        return selectOne(Wrappers.<WikiCatalogDO>lambdaQuery()
                .eq(WikiCatalogDO::getWikiId, wikiId)
                .eq(WikiCatalogDO::getLevel, WikiCatalogLevelEnum.TWO.getValue())
                .isNotNull(WikiCatalogDO::getArticleId)
                .orderByAsc(WikiCatalogDO::getId)
                .last("LIMIT 1"));
    }

    /**
     * 根据知识库ID 和文章ID 查询对应的目录。
     *
     * @param wikiId 知识库ID
     * @param articleId 文章ID
     * @return 根据知识库ID 和文章ID 查询对应的目录
     */
    default WikiCatalogDO selectByWikiIdAndArticleId(Long wikiId, Long articleId) {
        return selectOne(Wrappers.<WikiCatalogDO>lambdaQuery()
                .eq(WikiCatalogDO::getWikiId, wikiId)
                .eq(WikiCatalogDO::getArticleId, articleId));
    }

    /**
     * 查询上一篇文章。
     *
     * @param wikiId 知识库ID
     * @param catalogId 目录ID
     * @return 上一篇文章
     */
    default WikiCatalogDO selectPreArticle(Long wikiId, Long catalogId) {
        return selectOne(Wrappers.<WikiCatalogDO>lambdaQuery()
                .eq(WikiCatalogDO::getWikiId, wikiId)
                .isNotNull(WikiCatalogDO::getArticleId) // // article_id 字段不能为空
                .orderByDesc(WikiCatalogDO::getId) // 按文�?ID 倒序排列
                .lt(WikiCatalogDO::getId, catalogId) // 查询比当前目录ID 小的
                .last("limit 1") // 第一条记录即为上一篇文章
        );
    }

    /**
     * 读取知识库当前目录之后的相邻文章目录。
     *
     * @param wikiId 知识库ID
     * @param id 记录ID
     * @return 知识库当前目录之后的相邻文章目录
     */
    default WikiCatalogDO selectNextArticle(Long wikiId, Long id) {
        return selectOne(Wrappers.<WikiCatalogDO>lambdaQuery()
                .eq(WikiCatalogDO::getWikiId, wikiId)
                .isNotNull(WikiCatalogDO::getArticleId) // // article_id 字段不能为空
                .orderByAsc(WikiCatalogDO::getId) // 按目录ID 升序排列
                .gt(WikiCatalogDO::getId, id) // 获取比当前目录ID 大的
                .last("limit 1") // 第一条记录即为下一篇文章
        );
    }

    /**
     * 查询指定知识库的目录总数。
     *
     * @param wikiId 知识库ID
     * @return 知识库目录总数
     */
    default Long selectSumByWikiId(Long wikiId) {
        return selectCount(Wrappers.<WikiCatalogDO>lambdaQuery()
                .eq(WikiCatalogDO::getWikiId, wikiId)
                .eq(WikiCatalogDO::getLevel, WikiCatalogLevelEnum.TWO.getValue())
                .eq(WikiCatalogDO::getIsDeleted, false));
    }
}
