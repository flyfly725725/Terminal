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
 * 用户角色关联实体类
 *
 * @Author: Smile
 * @Create: 26-7-9 19:03
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("sys_user_role")
public class SysUserRoleDO {

    /**
     * 主键UUID
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 用户UUID
     */
    private String userUuid;

    /**
     * 角色标识
     */
    private String roleKey;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 逻辑删除（0：未删除，1：已删除）
     */
    private Integer isDeleted;
}
