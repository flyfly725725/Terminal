package com.terminal.admin.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.admin.model.vo.role.*;
import com.terminal.admin.service.AdminRoleService;
import com.terminal.common.domain.entity.SysRoleDO;
import com.terminal.common.domain.entity.SysUserRoleDO;
import com.terminal.common.domain.mapper.SysRoleMapper;
import com.terminal.common.domain.mapper.SysUserRoleMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * ClassName: AdminRoleServiceImpl
 * Package: com.terminal.admin.service.impl
 * Description: 后台角色管理服务实现
 *
 * @Author: Smile
 * @Create: 25-7-13
 * @Version 1.0
 */
@Service
public class AdminRoleServiceImpl implements AdminRoleService {

    @Resource
    private SysRoleMapper sysRoleMapper;

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 角色分页列表。
     *
     * @param reqVO 角色分页查询请求
     * @return 分页查询响应参数工具类
     */
    @Override
    public PageResult findRolePageList(FindRolePageListReqVO reqVO) {
        Page<SysRoleDO> page = new Page<>(reqVO.getCurrent(), reqVO.getSize());

        LambdaQueryWrapper<SysRoleDO> wrapper = new LambdaQueryWrapper<SysRoleDO>()
                .like(StrUtil.isNotBlank(reqVO.getRoleKey()), SysRoleDO::getRoleKey, reqVO.getRoleKey())
                .like(StrUtil.isNotBlank(reqVO.getRoleName()), SysRoleDO::getRoleName, reqVO.getRoleName())
                .eq(SysRoleDO::getIsDeleted, 0)
                .orderByAsc(SysRoleDO::getSortOrder);

        Page<SysRoleDO> rolePage = sysRoleMapper.selectPage(page, wrapper);

        List<FindRolePageListRspVO> voList = rolePage.getRecords().stream()
                .map(role -> FindRolePageListRspVO.builder()
                        .id(role.getId())
                        .roleKey(role.getRoleKey())
                        .roleName(role.getRoleName())
                        .description(role.getDescription())
                        .sortOrder(role.getSortOrder())
                        .createTime(role.getCreateTime())
                        .build())
                .collect(Collectors.toList());

        return PageResult.success(rolePage.getTotal(), rolePage.getCurrent(), rolePage.getSize(), voList);
    }

    /**
     * 角色详情。
     *
     * @param id 记录ID
     * @return 响应参数工具类
     */
    @Override
    public Result findRoleDetail(String id) {
        SysRoleDO roleDO = sysRoleMapper.selectById(id);
        if (roleDO == null) {
            throw new BizException(ResultCodeEnum.ROLE_NOT_FOUND);
        }

        // 统计关联用户数量
        LambdaQueryWrapper<SysUserRoleDO> wrapper = new LambdaQueryWrapper<SysUserRoleDO>()
                .eq(SysUserRoleDO::getRoleKey, roleDO.getRoleKey())
                .eq(SysUserRoleDO::getIsDeleted, 0);
        Long userCount = sysUserRoleMapper.selectCount(wrapper);

        FindRoleDetailRspVO detailVO = FindRoleDetailRspVO.builder()
                .id(roleDO.getId())
                .roleKey(roleDO.getRoleKey())
                .roleName(roleDO.getRoleName())
                .description(roleDO.getDescription())
                .sortOrder(roleDO.getSortOrder())
                .createTime(roleDO.getCreateTime())
                .updateTime(roleDO.getUpdateTime())
                .userCount(userCount.intValue())
                .build();

        return Result.success(detailVO);
    }

    /**
     * 新增角色。
     *
     * @param reqVO 新增角色请求
     * @return 响应参数工具类
     */
    @Override
    public Result addRole(AddRoleReqVO reqVO) {
        // 检查角色标识是否已存在
        SysRoleDO existRole = sysRoleMapper.findByRoleKey(reqVO.getRoleKey());
        if (existRole != null) {
            throw new BizException(ResultCodeEnum.ROLE_KEY_ALREADY_EXISTS);
        }

        SysRoleDO roleDO = SysRoleDO.builder()
                .roleKey(reqVO.getRoleKey())
                .roleName(reqVO.getRoleName())
                .description(reqVO.getDescription())
                .sortOrder(reqVO.getSortOrder() != null ? reqVO.getSortOrder() : 0)
                .isDeleted(0)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        sysRoleMapper.insert(roleDO);

        return Result.success();
    }

    /**
     * 更新角色。
     *
     * @param reqVO 更新角色请求
     * @return 响应参数工具类
     */
    @Override
    public Result updateRole(UpdateRoleReqVO reqVO) {
        SysRoleDO roleDO = sysRoleMapper.selectById(reqVO.getId());
        if (roleDO == null) {
            throw new BizException(ResultCodeEnum.ROLE_NOT_FOUND);
        }

        // 如果修改了角色标识，检查是否已存在
        if (StrUtil.isNotBlank(reqVO.getRoleKey()) && !reqVO.getRoleKey().equals(roleDO.getRoleKey())) {
            SysRoleDO existRole = sysRoleMapper.findByRoleKey(reqVO.getRoleKey());
            if (existRole != null) {
                throw new BizException(ResultCodeEnum.ROLE_KEY_ALREADY_EXISTS);
            }
            roleDO.setRoleKey(reqVO.getRoleKey());
        }

        if (StrUtil.isNotBlank(reqVO.getRoleName())) {
            roleDO.setRoleName(reqVO.getRoleName());
        }
        if (StrUtil.isNotBlank(reqVO.getDescription())) {
            roleDO.setDescription(reqVO.getDescription());
        }
        if (reqVO.getSortOrder() != null) {
            roleDO.setSortOrder(reqVO.getSortOrder());
        }
        roleDO.setUpdateTime(LocalDateTime.now());

        sysRoleMapper.updateById(roleDO);

        return Result.success();
    }

    /**
     * 删除角色（逻辑删除）。
     *
     * @param reqVO 删除角色请求
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteRole(DeleteRoleReqVO reqVO) {
        SysRoleDO roleDO = sysRoleMapper.selectById(reqVO.getId());
        if (roleDO == null) {
            throw new BizException(ResultCodeEnum.ROLE_NOT_FOUND);
        }

        // 检查是否有用户关联此角色
        LambdaQueryWrapper<SysUserRoleDO> wrapper = new LambdaQueryWrapper<SysUserRoleDO>()
                .eq(SysUserRoleDO::getRoleKey, roleDO.getRoleKey())
                .eq(SysUserRoleDO::getIsDeleted, 0);
        Long userCount = sysUserRoleMapper.selectCount(wrapper);
        if (userCount > 0) {
            throw new BizException(ResultCodeEnum.ROLE_HAS_USERS);
        }

        // 逻辑删除角色
        roleDO.setIsDeleted(1);
        roleDO.setUpdateTime(LocalDateTime.now());
        sysRoleMapper.updateById(roleDO);

        return Result.success();
    }

    /**
     * 分配角色给用户。
     *
     * @param reqVO 分配角色请求
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result assignRoleToUser(AssignRoleReqVO reqVO) {
        Set<String> roleKeys = new HashSet<>(reqVO.getRoleKeys());
        LambdaQueryWrapper<SysRoleDO> roleWrapper = new LambdaQueryWrapper<SysRoleDO>()
                .in(SysRoleDO::getRoleKey, roleKeys)
                .eq(SysRoleDO::getIsDeleted, 0);
        List<SysRoleDO> roles = sysRoleMapper.selectList(roleWrapper);
        if (roles.size() != roleKeys.size()) {
            throw new BizException(ResultCodeEnum.ROLE_NOT_FOUND);
        }

        LambdaQueryWrapper<SysUserRoleDO> userRoleWrapper = new LambdaQueryWrapper<SysUserRoleDO>()
                .eq(SysUserRoleDO::getUserUuid, reqVO.getUserUuid());
        List<SysUserRoleDO> userRoles = sysUserRoleMapper.selectList(userRoleWrapper);
        Map<String, SysUserRoleDO> userRoleMap = userRoles.stream().collect(Collectors.toMap(
                SysUserRoleDO::getRoleKey, Function.identity(),
                (first, second) -> Integer.valueOf(0).equals(first.getIsDeleted()) ? first : second));

        for (SysUserRoleDO userRole : userRoles) {
            if (!roleKeys.contains(userRole.getRoleKey()) && Integer.valueOf(0).equals(userRole.getIsDeleted())) {
                userRole.setIsDeleted(1);
                sysUserRoleMapper.updateById(userRole);
            }
        }

        for (String roleKey : roleKeys) {
            SysUserRoleDO userRole = userRoleMap.get(roleKey);
            if (userRole == null) {
                userRole = SysUserRoleDO.builder()
                        .userUuid(reqVO.getUserUuid())
                        .roleKey(roleKey)
                        .createTime(LocalDateTime.now())
                        .isDeleted(0)
                        .build();
                sysUserRoleMapper.insert(userRole);
            } else if (Integer.valueOf(1).equals(userRole.getIsDeleted())) {
                userRole.setIsDeleted(0);
                sysUserRoleMapper.updateById(userRole);
            }
        }

        return Result.success();
    }

    /**
     * 移除用户角色。
     *
     * @param reqVO 移除角色请求
     * @return 响应参数工具类
     */
    @Override
    public Result removeRoleFromUser(RemoveRoleReqVO reqVO) {
        LambdaQueryWrapper<SysUserRoleDO> wrapper = new LambdaQueryWrapper<SysUserRoleDO>()
                .eq(SysUserRoleDO::getUserUuid, reqVO.getUserUuid())
                .eq(SysUserRoleDO::getRoleKey, reqVO.getRoleKey())
                .eq(SysUserRoleDO::getIsDeleted, 0);
        SysUserRoleDO userRoleDO = sysUserRoleMapper.selectOne(wrapper);
        if (userRoleDO == null) {
            throw new BizException(ResultCodeEnum.ROLE_NOT_ASSIGNED);
        }

        // 逻辑删除
        userRoleDO.setIsDeleted(1);
        sysUserRoleMapper.updateById(userRoleDO);

        return Result.success();
    }
}
