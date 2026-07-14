package com.terminal.admin.model.vo.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 更新用户状态请求（冻结/解冻）
 */
@Data
@ApiModel(value = "更新用户状态请求")
public class UpdateUserStateReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @ApiModelProperty(value = "用户UUID", required = true)
    private String uuid;

    @NotNull(message = "用户状态不能为空")
    @ApiModelProperty(value = "用户状态：0正常，1冻结", required = true)
    private Integer state;
}
