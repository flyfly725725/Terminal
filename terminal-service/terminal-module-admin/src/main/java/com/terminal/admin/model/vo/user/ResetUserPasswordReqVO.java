package com.terminal.admin.model.vo.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 管理员重置用户密码请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "管理员重置用户密码请求")
public class ResetUserPasswordReqVO {

    @NotBlank(message = "用户UUID不能为空")
    @ApiModelProperty(value = "用户UUID", required = true)
    private String uuid;
}
