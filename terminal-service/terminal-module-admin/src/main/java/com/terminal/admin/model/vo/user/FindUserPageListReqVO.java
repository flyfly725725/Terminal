package com.terminal.admin.model.vo.user;

import com.terminal.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户分页查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "用户分页查询请求")
public class FindUserPageListReqVO extends BasePageQuery {

    @ApiModelProperty(value = "用户名")
    private String username;

    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "用户状态：0正常，1冻结，2已删除")
    private Integer state;
}
