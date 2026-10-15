package com.terminal.admin.model.vo.feedback;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 反馈分页查询响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "反馈分页查询响应")
public class FindFeedbackPageListRspVO {

    private Long id;

    private String title;

    private Integer status;

    private String userUuid;

    @ApiModelProperty(value = "提交人昵称")
    private String submitterNickname;

    @ApiModelProperty(value = "处理人昵称")
    private String handlerNickname;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private LocalDateTime handleTime;

    @ApiModelProperty(value = "当前用户是否可以删除")
    private Boolean canDelete;
}
