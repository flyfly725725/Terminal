package com.terminal.admin.event.subscriber;

import com.terminal.admin.event.PublishArticleEvent;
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
 * ClassName: PublishArticleSubscriber
 * Package: com.terminal.admin.event.subscriber
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-16 21:44
 * @Version 1.0
 */
@Component
@Slf4j
public class PublishArticleSubscriber implements ApplicationListener<PublishArticleEvent> {

    @Autowired
    private LuceneHelper luceneHelper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleContentMapper articleContentMapper;

    /**
     * 接收文章发布事件，为当前已发布且未删除的文章建立搜索文档。
     *
     * @param event 文章发布事件
     */
    @Override
    @Async("threadPoolTaskExecutor")
    public void onApplicationEvent(PublishArticleEvent event) {
        // 在这里处理收到的事件，可以是任何逻辑操作
        Long articleId = event.getArticleId();

        // 获取当前线程名称
        String threadName = Thread.currentThread().getName();

        log.info("==> threadName: {}", threadName);
        log.info("==> 文章发布事件消费成功，articleId: {}", articleId);

        // 搜索新发布的文章
        ArticleDO articleDO = articleMapper.selectById(articleId);
        Term condition = new Term(ArticleIndex.COLUMN_ID, String.valueOf(articleId));
        if (articleDO == null || !Boolean.FALSE.equals(articleDO.getIsDeleted())
                || !ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode().equals(articleDO.getStatus())) {
            luceneHelper.deleteDocument(ArticleIndex.NAME, condition);
            return;
        }
        // 这里也将文字正文保存到了文档中，但是检索的时候并没有查询正文，小伙伴们可自行决定是否要将正文，添加到检索字段中
        ArticleContentDO articleContentDO = articleContentMapper.selectByArticleId(articleId);

        // 构建文档
        Document document = new Document();
        document.add(new TextField(ArticleIndex.COLUMN_ID, String.valueOf(articleId), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_TITLE, articleDO.getTitle(), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_COVER, articleDO.getCover(), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_SUMMARY, articleDO.getSummary(), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_CONTENT, articleContentDO.getContent(), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_CREATE_TIME, Constants.DATE_TIME_FORMATTER.format(articleDO.getCreateTime()), Field.Store.YES));

        // 添加文档
        long count = luceneHelper.updateDocument(ArticleIndex.NAME, document, condition);

        log.info("==> 添加文章对应 Lucene 文档结束，articleId: {}，受影响行数: {}", articleId, count);
    }
}
