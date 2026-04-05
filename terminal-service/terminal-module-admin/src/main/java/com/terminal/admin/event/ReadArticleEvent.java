package com.terminal.admin.event;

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

    public ReadArticleEvent(Object source, Long articleId) {
        super(source);
        this.articleId = articleId;
    }
}
