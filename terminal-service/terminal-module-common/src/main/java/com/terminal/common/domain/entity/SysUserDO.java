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
 * 用户信息实体类
 *
 * @Author: Smile
 * @Create: 26-6-30 10:00
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("sys_user")
public class SysUserDO {

    /**
     * 用户唯一id（UUID）
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String uuid;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 用户昵称
     */
    private String nickName;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 位置
     */
    private String location;

    /**
     * 用户邮箱
     */
    private String email;

    /**
     * 性别
     */
    private String gender;

    /**
     * 用户备注（各平台中的用户个人介绍）
     */
    private String remark;

    /**
     * 职业
     */
    private String occupation;

    /**
     * 用户来源
     */
    private String source;

    /**
     * 用户状态（0：正常，1：冻结，2：已删除）
     */
    private Integer state;

    /**
     * 最后登录ip
     */
    private String loginIp;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 逻辑删除（0：未删除，1：已删除）
     */
    private Integer isDeleted;
}
