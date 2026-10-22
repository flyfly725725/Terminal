package com.terminal.search.runner;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.constant.Constants;
import com.terminal.common.domain.entity.ArticleContentDO;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.mapper.ArticleContentMapper;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.search.LuceneHelper;
import com.terminal.search.config.LuceneProperties;
import com.terminal.search.index.ArticleIndex;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

/**
 * ClassName: InitLuceneIndexRunner
 * Package: com.terminal.search.runner
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-15 21:16
 * @Version 1.0
 */

@Component
@Slf4j
public class InitLuceneIndexRunner implements CommandLineRunner {

    @Autowired
    private LuceneProperties luceneProperties;
    @Autowired
    private LuceneHelper luceneHelper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleContentMapper articleContentMapper;

    /**
     * 应用启动时以已发布且未删除的文章重建 Lucene 索引。
     *
     * @param args 启动参数
     */
    @Override
    public void run(String... args) throws Exception {
        log.info("====> 开始初始化 Lucene 索引...<====");

        // 查询所有文章
        List<ArticleDO> articleDOS = articleMapper.selectList(Wrappers.lambdaQuery(ArticleDO.class)
                .eq(ArticleDO::getIsDeleted, false)
                .eq(ArticleDO::getStatus, ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode()));

        // 没有已发布文章时也重建空索引，清除历史残留文档。

        // 若配置文件中未配置索引存放目录，日志提示错误信息
        if (StringUtils.isBlank(luceneProperties.getIndexDir())) {
            log.error("==> 未指定 Lucene 索引存放位置，需要在 application.yml 文件中添加路径配置..");
            return;
        }

        // 文章索引存放目录为 /app/weblog/lucene-index/article
        String articleIndexDir = luceneProperties.getIndexDir() + File.separator + ArticleIndex.NAME;

        List<Document> documents = Lists.newArrayList();
        articleDOS.forEach(articleDO -> {
            Long articleId = articleDO.getId();

            // 查询文章正文
            ArticleContentDO articleContentDO = articleContentMapper.selectByArticleId(articleId);
            // 构建文档
            Document document = new Document();
            // 设置文档字段 Field
            document.add(new TextField(ArticleIndex.COLUMN_ID, String.valueOf(articleId), Field.Store.YES));
            document.add(new TextField(ArticleIndex.COLUMN_TITLE, articleDO.getTitle(), Field.Store.YES));
            document.add(new TextField(ArticleIndex.COLUMN_COVER, articleDO.getCover(), Field.Store.YES));
            document.add(new TextField(ArticleIndex.COLUMN_SUMMARY, articleDO.getSummary(), Field.Store.YES));
            document.add(new TextField(ArticleIndex.COLUMN_CONTENT, articleContentDO.getContent(), Field.Store.YES));
            document.add(new TextField(ArticleIndex.COLUMN_CREATE_TIME, Constants.DATE_TIME_FORMATTER.format(articleDO.getCreateTime()), Field.Store.YES));
            documents.add(document);
        });

        // 创建索引
        luceneHelper.createIndex(ArticleIndex.NAME, documents);

        log.info("==> 结束初始化 Lucene 索引...");
    }
}
