package com.terminal.admin.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 文章删除事件。
 *
 * @Author : Smile
 * @Create : 25-9-16 21:47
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
