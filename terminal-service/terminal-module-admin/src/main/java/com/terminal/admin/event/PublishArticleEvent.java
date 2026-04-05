package com.terminal.admin.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * ClassName: PublishArticleEvent
 * Package: com.terminal.admin.event.subscriber
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-16 21:37
 * @Version 1.0
 */
@Getter
public class PublishArticleEvent extends ApplicationEvent {

    /**
     * 文章 ID
     */
    private Long articleId;

    public PublishArticleEvent(Object source, Long articleId) {
        super(source);
        this.articleId = articleId;
    }
}
