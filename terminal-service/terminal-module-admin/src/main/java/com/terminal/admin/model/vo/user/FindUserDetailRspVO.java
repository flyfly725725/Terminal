package com.terminal.admin.model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户详情响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户详情响应")
public class FindUserDetailRspVO {

    @Schema(description = "用户UUID")
    private String uuid;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "位置")
    private String location;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "职业")
    private String occupation;

    @Schema(description = "用户来源")
    private String source;

    @Schema(description = "用户状态：0正常，1冻结，2已删除")
    private Integer state;

    @Schema(description = "最后登录IP")
    private String loginIp;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "角色列表")
    private List<String> roles;
}
