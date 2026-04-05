package com.terminal.admin.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * ClassName: UpdateArticleEvent
 * Package: com.terminal.admin.event
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-16 21:49
 * @Version 1.0
 */
@Getter
public class UpdateArticleEvent extends ApplicationEvent {

    /**
     * 文章 ID
     */
    private Long articleId;

    public UpdateArticleEvent(Object source, Long articleId) {
        super(source);
        this.articleId = articleId;
    }
}
