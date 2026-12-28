package com.terminal.admin.model.vo.session;

import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 在线会话分页和筛选参数。
 */
@Data
public class FindOnlineSessionPageListReqVO {

    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码不能小于 1")
    private Long current = 1L;

    @NotNull(message = "每页条数不能为空")
    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    private Long size = 10L;

    @Size(max = 254, message = "用户关键词不能超过 254 个字符")
    private String keyword;

    @Size(max = 64, message = "登录 IP 筛选条件不能超过 64 个字符")
    private String loginIp;

    @Pattern(regexp = "WEB|ADMIN|MP", message = "登录端类型不合法")
    private String clientType;
}
