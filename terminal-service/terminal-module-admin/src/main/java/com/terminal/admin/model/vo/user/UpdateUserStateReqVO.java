package com.terminal.admin.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 更新用户状态请求（冻结/解冻）
 */
@Data
@Schema(description = "更新用户状态请求")
public class UpdateUserStateReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @Schema(description = "用户UUID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String uuid;

    @NotNull(message = "用户状态不能为空")
    @Schema(description = "用户状态：0正常，1冻结", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer state;
}
