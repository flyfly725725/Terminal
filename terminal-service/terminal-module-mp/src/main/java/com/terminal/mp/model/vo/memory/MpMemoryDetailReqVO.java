package com.terminal.mp.model.vo.memory;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * 小程序碎记详情请求 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "小程序碎记详情请求 VO")
public class MpMemoryDetailReqVO {

    /**
     * 碎记 ID
     */
    @NotBlank(message = "碎记ID不能为空")
    private String id;
}
