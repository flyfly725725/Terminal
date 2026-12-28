package com.terminal.admin.model.vo.tag;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 添加标签VO。
 *
 * @Author : Smile
 * @Create : 25-7-19 23:44
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "添加标签VO")
public class AddTagReqVO {

    @NotBlank(message = "标签名称不能为空")
    @Size(max = 10, message = "标签名称不能超过10个字")
    private String name;

}
