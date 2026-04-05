package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.config.InsertBatchMapper;
import com.terminal.common.domain.entity.ArticleTagRelDO;

import java.util.List;

/**
 * ClassName: ArticleTagRelMapper
 * Package: com.terminal.weblog.common.domain.mapper
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-13 21:14
 * @Version 1.0
 */
public interface ArticleTagRelMapper extends InsertBatchMapper<ArticleTagRelDO> {

    /**
     * 根据文章 ID 删除标签关系
     *
     * @param id
     * @return
     */
    default int deleteByArticleId(Long id) {
        return delete(Wrappers.<ArticleTagRelDO>lambdaQuery()
                .eq(ArticleTagRelDO::getArticleId, id));
    }

    /**
     * 根据文章 ID 查询标签关系
     * @param id
     * @return R
     */
    default List<ArticleTagRelDO> selectByArticleId(Long id) {
        return selectList(Wrappers.<ArticleTagRelDO>lambdaQuery()
                .eq(ArticleTagRelDO::getArticleId, id));
    }

    /**
     * 根据标签 ID 查询
     * @param tagId
     * @return
     */
    default ArticleTagRelDO selectOneByTagId(Long tagId) {
        return selectOne(Wrappers.<ArticleTagRelDO>lambdaQuery()
                .eq(ArticleTagRelDO::getTagId, tagId)
                .last("LIMIT 1"));
    }

    default List<ArticleTagRelDO> selectByArticleIds(List<Long> articleIds){
        return selectList(Wrappers.<ArticleTagRelDO>lambdaQuery().in(ArticleTagRelDO::getArticleId, articleIds));
    }

    /**
     * 查询该标�?ID 下所有关联记�?
     * @param tagId
     * @return
     */
    default List<ArticleTagRelDO> selectByTagId(Long tagId) {
        return selectList(Wrappers.<ArticleTagRelDO>lambdaQuery()
                .eq(ArticleTagRelDO::getTagId, tagId));
    }
}
