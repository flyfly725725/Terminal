package com.terminal.admin.model.vo.interaction;

import com.terminal.common.model.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 互动记录分页请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FindInteractionPageListReqVO extends BasePageQuery {

    private String articleTitle;
    private String userKeyword;
    private LocalDate startDate;
    private LocalDate endDate;
}
