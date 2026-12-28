package com.terminal.admin.model.vo.feedback;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "反馈分页查询响应")
public class FindFeedbackPageListRspVO {

    private Long id;

    private String title;

    private Integer status;

    private String userUuid;

    @Schema(description = "提交人昵称")
    private String submitterNickname;

    @Schema(description = "处理人昵称")
    private String handlerNickname;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private LocalDateTime handleTime;

    @Schema(description = "当前用户是否可以删除")
    private Boolean canDelete;
}
