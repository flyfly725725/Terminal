package com.terminal.admin.event.subscriber;

import com.terminal.admin.event.UpdateArticleEvent;
import com.terminal.common.constant.Constants;
import com.terminal.common.domain.entity.ArticleContentDO;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.mapper.ArticleContentMapper;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.search.LuceneHelper;
import com.terminal.search.index.ArticleIndex;
import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.Term;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * ClassName: UpdateArticleSubscriber
 * Package: com.terminal.admin.event.subscriber
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-16 21:50
 * @Version 1.0
 */
@Component
@Slf4j
public class UpdateArticleSubscriber implements ApplicationListener<UpdateArticleEvent> {

    @Autowired
    private LuceneHelper luceneHelper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleContentMapper articleContentMapper;

    /**
     * 接收文章更新事件，同步搜索文档或移除不再公开的文章索引。
     *
     * @param event 文章更新事件
     */
    @Override
    @Async("threadPoolTaskExecutor")
    public void onApplicationEvent(UpdateArticleEvent event) {
        // 在这里处理收到的事件，可以是任何逻辑操作
        Long articleId = event.getArticleId();

        // 获取当前线程名称
        String threadName = Thread.currentThread().getName();

        log.info("==> threadName: {}", threadName);
        log.info("==> 文章更新事件消费成功，articleId: {}", articleId);

        // 查询文章数据
        ArticleDO articleDO = articleMapper.selectById(articleId);
        Term condition = new Term(ArticleIndex.COLUMN_ID, String.valueOf(articleId));
        if (articleDO == null || !Boolean.FALSE.equals(articleDO.getIsDeleted())
                || !ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode().equals(articleDO.getStatus())) {
            luceneHelper.deleteDocument(ArticleIndex.NAME, condition);
            return;
        }
        ArticleContentDO articleContentDO = articleContentMapper.selectByArticleId(articleId);

        // 构建文档
        Document document = new Document();
        document.add(new TextField(ArticleIndex.COLUMN_ID, String.valueOf(articleId), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_TITLE, articleDO.getTitle(), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_COVER, articleDO.getCover(), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_SUMMARY, articleDO.getSummary(), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_CONTENT, articleContentDO.getContent(), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_CREATE_TIME, Constants.DATE_TIME_FORMATTER.format(articleDO.getCreateTime()), Field.Store.YES));

        // 更新条件（通过文章 ID 来更新）

        long count = luceneHelper.updateDocument(ArticleIndex.NAME, document, condition);

        log.info("==> 更新文章对应 Lucene 文档结束，articleId: {}，受影响行数: {}", articleId, count);
    }
}
