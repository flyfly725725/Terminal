package com.terminal.common.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户认证方式实体类
 *
 * @Author: Smile
 * @Create: 26-6-30 10:30
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("sys_user_auth")
public class SysUserAuthDO {

    /**
     * 主键UUID
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 关联 sys_user.uuid
     */
    private String userUuid;

    /**
     * 认证类型：USERNAME / WECHAT / PHONE
     */
    private String authType;

    /**
     * 认证标识：用户名 / openid / 手机号
     */
    private String authId;

    /**
     * 凭证：密码hash
     */
    private String credential;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 逻辑删除（0：未删除，1：已删除）
     */
    private Integer isDeleted;
}
