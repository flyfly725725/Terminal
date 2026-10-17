package com.terminal.common.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * ClassName: ReadArticleEvent
 * Package: com.terminal.weblog.admin.event
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-26 22:16
 * @Version 1.0
 */
@Getter
public class ReadArticleEvent extends ApplicationEvent {

    /**
     * 文章 ID
     */
    private Long articleId;

    /**
     * 阅读时文章作者 UUID
     */
    private String authorId;

    public ReadArticleEvent(Object source, Long articleId, String authorId) {
        super(source);
        this.articleId = articleId;
        this.authorId = authorId;
    }
}
