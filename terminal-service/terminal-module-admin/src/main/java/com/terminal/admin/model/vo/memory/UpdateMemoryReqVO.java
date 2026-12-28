package com.terminal.admin.model.vo.memory;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 更新VO。
 *
 * @author smile
 * @create 26-5-26 15:14
 */

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Schema(description = "更新VO")
public class UpdateMemoryReqVO {

    @NotBlank(message = "ID 不能为空")
    private String id;

    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空")
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 类型
     */
    @NotNull(message = "类型不能为空")
    private Integer type;

    /**
     * 记录时间
     */
    @NotNull(message = "记录时间不能为空")
    private LocalDate recordTime;

}
