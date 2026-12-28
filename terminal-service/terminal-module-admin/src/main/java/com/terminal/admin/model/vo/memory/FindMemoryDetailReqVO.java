package com.terminal.admin.model.vo.memory;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * 查询碎记详情 VO。
 *
 * @author smile
 * @create 26-6-18 00:00
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "查询碎记详情 VO")
public class FindMemoryDetailReqVO {

    /**
     * ID
     */
    @NotBlank(message = "ID 不能为空")
    private String id;

}
