package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.ArticleContentDO;

/**
 * ClassName: ArticleContentMapper
 * Package: com.terminal.weblog.common.domain.mapper
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-13 21:12
 * @Version 1.0
 */
public interface ArticleContentMapper extends BaseMapper<ArticleContentDO> {

    /**
     * 根据文章 ID 删除文章内容。
     *
     * @param id 文章ID
     * @return 受影响记录数
     */
    default int deleteByArticleId(Long id) {
        return delete(Wrappers.<ArticleContentDO>lambdaQuery()
                .eq(ArticleContentDO::getArticleId, id));
    }

    /**
     * 根据文章 ID 查询文章内容。
     *
     * @param id 文章ID
     * @return 文章正文实体
     */
    default ArticleContentDO selectByArticleId(Long id) {
        return selectOne(Wrappers.<ArticleContentDO>lambdaQuery()
                .eq(ArticleContentDO::getArticleId, id));
    }

    /**
     * 根据文章 ID 更新文章内容。
     *
     * @param contentDO 文章正文实体
     * @return 受影响记录数
     */
    default int updateByArticleId(ArticleContentDO contentDO){
        return update(contentDO,
                Wrappers.<ArticleContentDO>lambdaQuery()
                        .eq(ArticleContentDO::getArticleId, contentDO.getArticleId()));
    };
}
