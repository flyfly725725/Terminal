package com.terminal.admin.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 删除用户请求
 */
@Data
@Schema(description = "删除用户请求")
public class DeleteUserReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @Schema(description = "用户UUID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String uuid;
}
