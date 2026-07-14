package com.terminal.admin.model.vo.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;

/**
 * 创作者修改用户信息请求
 */
@Data
@ApiModel(value = "创作者修改用户信息请求")
public class CreatorUpdateUserReqVO {

    @Size(min = 2, max = 20, message = "昵称长度为2-20个字符")
    @ApiModelProperty(value = "用户昵称")
    private String nickName;

    @ApiModelProperty(value = "头像")
    private String avatar;

    @ApiModelProperty(value = "性别")
    private String gender;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "职业")
    private String occupation;
}
