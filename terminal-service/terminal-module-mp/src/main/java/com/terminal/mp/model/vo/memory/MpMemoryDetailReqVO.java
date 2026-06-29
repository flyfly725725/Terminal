package com.terminal.mp.model.vo.memory;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 小程序碎记详情请求 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "小程序碎记详情请求 VO")
public class MpMemoryDetailReqVO {

    /**
     * 碎记 ID
     */
    @NotBlank(message = "碎记ID不能为空")
    private String id;
}
