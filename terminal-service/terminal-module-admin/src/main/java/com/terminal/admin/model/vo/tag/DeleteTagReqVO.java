package com.terminal.admin.model.vo.tag;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 删除标签入参VO。
 *
 * @Author : Smile
 * @Create : 25-8-4 20:55
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "删除标签入参VO")
public class DeleteTagReqVO {

    @NotNull(message = "分类id不能为空")
    private Long id;


}
