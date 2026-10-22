package com.terminal.admin.event.subscriber;

import com.terminal.common.event.ReadArticleEvent;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.StatisticsArticlePVMapper;
import com.terminal.common.domain.mapper.StatisticsCreatorArticlePVMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * ClassName: ReadArticleSubscriber
 * Package: com.terminal.weblog.admin.event.subscriber
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-26 22:17
 * @Version 1.0
 */
@Component
@Slf4j
public class ReadArticleSubscriber implements ApplicationListener<ReadArticleEvent> {

    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private StatisticsArticlePVMapper articlePVMapper;
    @Autowired
    private StatisticsCreatorArticlePVMapper creatorArticlePVMapper;


    /**
     * 接收文章阅读事件，累加文章、全站及作者当日访问量。
     *
     * @param event 文章阅读事件
     */
    @Override
    //异步线程，并指定线程池名
    @Async("threadPoolTaskExecutor")
    public void onApplicationEvent(ReadArticleEvent event) {
        // 在这里处理收到的事件，可以是任何逻辑操作
        Long articleId = event.getArticleId();

        // 获取当前线程名称
        String threadName = Thread.currentThread().getName();

        log.info("==> threadName: {}", threadName);
        log.info("==> 文章阅读事件消费成功，articleId: {}", articleId);

        //articleMapper.increaseReadNum(articleId);

        // 执行文章阅读次数+1
        articleMapper.increaseReadNum(articleId);
        log.info("==> 文章阅读次数+1 操作成功，articleId: {}", articleId);

        // 当日文章 PV 访问次数+1
        LocalDate currDate = LocalDate.now();
        articlePVMapper.increasePVCount(currDate);
        log.info("==> 当日文章 PV 访问次数+1 操作成功，date: {}", currDate);

        if (event.getAuthorId() != null && !event.getAuthorId().isBlank()) {
            creatorArticlePVMapper.increasePVCount(event.getAuthorId(), currDate);
            log.info("==> 作者文章 PV 访问次数+1，authorId: {}, date: {}", event.getAuthorId(), currDate);
        }
    }
}
