package com.terminal.admin.model.vo.interaction;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评论管理分页请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FindCommentPageListReqVO extends FindInteractionPageListReqVO {

    private Integer status;
}
