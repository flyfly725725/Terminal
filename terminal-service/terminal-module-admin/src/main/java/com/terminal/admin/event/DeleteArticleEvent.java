package com.terminal.admin.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * ClassName: DeleteArticleEvent
 * Package: com.terminal.admin.event
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-16 21:47
 * @Version 1.0
 */
@Getter
public class DeleteArticleEvent extends ApplicationEvent {

    /**
     * 文章 ID
     */
    private Long articleId;

    public DeleteArticleEvent(Object source, Long articleId) {
        super(source);
        this.articleId = articleId;
    }
}
