package com.terminal.admin.model.vo.memory;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * 删除VO。
 *
 * @author smile
 * @create 26-5-26 11:55
 */

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Schema(description = "删除VO")
public class DeleteMemoryReqVO {

    @NotBlank(message = "ID 不能为空")
    private String id;

}
