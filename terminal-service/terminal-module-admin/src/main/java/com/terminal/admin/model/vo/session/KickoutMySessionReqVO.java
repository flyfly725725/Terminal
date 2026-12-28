package com.terminal.admin.model.vo.session;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 下线单个设备使用的会话摘要。
 */
@Data
public class KickoutMySessionReqVO {

    @NotBlank(message = "会话标识不能为空")
    @Pattern(regexp = "[0-9a-f]{64}", message = "会话标识格式不合法")
    private String sessionKey;
}
