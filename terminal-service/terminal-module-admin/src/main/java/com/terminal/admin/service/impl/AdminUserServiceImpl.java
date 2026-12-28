package com.terminal.admin.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.admin.model.vo.user.*;
import com.terminal.admin.service.AdminUserService;
import com.terminal.common.constant.RedisKeyConstants;
import com.terminal.common.domain.entity.SysUserAuthDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.entity.SysUserRoleDO;
import com.terminal.common.domain.mapper.SysUserAuthMapper;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.domain.mapper.SysUserRoleMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.RoleEnum;
import com.terminal.common.enums.auth.AuthType;
import com.terminal.common.enums.auth.StateEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.MailUtil;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.RedisUtil;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * ClassName: AdminUserServiceImpl
 * Package: com.terminal.admin.service.impl
 * Description: 后台用户管理服务实现
 *
 * @Author: Smile
 * @Create: 25-6-25 21:42
 * @Version 1.0
 */
@Slf4j
@Service
public class AdminUserServiceImpl implements AdminUserService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String TEMP_PASSWORD_UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String TEMP_PASSWORD_LOWER = "abcdefghjkmnpqrstuvwxyz";
    private static final String TEMP_PASSWORD_DIGIT = "23456789";
    private static final String TEMP_PASSWORD_ALL = TEMP_PASSWORD_UPPER + TEMP_PASSWORD_LOWER + TEMP_PASSWORD_DIGIT;
    private static final int TEMP_PASSWORD_LENGTH = 12;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private SysUserAuthMapper sysUserAuthMapper;

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    @Resource
    private PasswordEncoder encoder;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private MailUtil mailUtil;

    /**
     * 获取当前登录用户信息。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findUserInfo() {
        String loginId = StpUtil.getLoginIdAsString();
        SysUserDO userDO = sysUserMapper.selectById(loginId);

        FindUserInfoRspVO userInfoRspVO = FindUserInfoRspVO.builder()
                .nickName(userDO.getNickName())
                .email(userDO.getEmail())
                .avatar(userDO.getAvatar())
                .gender(userDO.getGender())
                .remark(userDO.getRemark())
                .occupation(userDO.getOccupation())
                .build();
        return Result.success(userInfoRspVO);
    }

    /**
     * 用户分页列表。
     *
     * @param reqVO 用户分页查询请求
     * @return 分页查询响应参数工具类
     */
    @Override
    public PageResult findUserPageList(FindUserPageListReqVO reqVO) {
        Page<SysUserDO> page = new Page<>(reqVO.getCurrent(), reqVO.getSize());

        LambdaQueryWrapper<SysUserDO> wrapper = new LambdaQueryWrapper<SysUserDO>()
                .like(StrUtil.isNotBlank(reqVO.getUsername()), SysUserDO::getUserName, reqVO.getUsername())
                .like(StrUtil.isNotBlank(reqVO.getEmail()), SysUserDO::getEmail, reqVO.getEmail())
                .eq(reqVO.getState() != null, SysUserDO::getState, reqVO.getState())
                .eq(SysUserDO::getIsDeleted, 0)
                .orderByDesc(SysUserDO::getCreateTime);

        Page<SysUserDO> userPage = sysUserMapper.selectPage(page, wrapper);

        // 批量查询当前分页用户的角色
        List<String> userUuids = userPage.getRecords().stream()
                .map(SysUserDO::getUuid)
                .collect(Collectors.toList());

        Map<String, List<String>> userRolesMap = new HashMap<>();
        if (!userUuids.isEmpty()) {
            List<SysUserRoleDO> userRoles = sysUserRoleMapper.selectByUserUuids(userUuids);
            userRolesMap = userRoles.stream()
                    .collect(Collectors.groupingBy(
                            SysUserRoleDO::getUserUuid,
                            Collectors.mapping(SysUserRoleDO::getRoleKey, Collectors.toList())
                    ));
        }

        Map<String, List<String>> finalUserRolesMap = userRolesMap;
        List<FindUserPageListRspVO> voList = userPage.getRecords().stream()
                .map(user -> FindUserPageListRspVO.builder()
                        .uuid(user.getUuid())
                        .username(user.getUserName())
                        .nickname(user.getNickName())
                        .email(user.getEmail())
                        .avatar(user.getAvatar())
                        .gender(user.getGender())
                        .location(user.getLocation())
                        .source(user.getSource())
                        .loginIp(user.getLoginIp())
                        .state(user.getState())
                        .createTime(user.getCreateTime())
                        .roles(finalUserRolesMap.getOrDefault(user.getUuid(), Collections.emptyList()))
                        .build())
                .collect(Collectors.toList());

        return PageResult.success(userPage.getTotal(), userPage.getCurrent(), userPage.getSize(), voList);
    }

    /**
     * 用户详情。
     *
     * @param uuid 用户UUID
     * @return 响应参数工具类
     */
    @Override
    public Result findUserDetail(String uuid) {
        SysUserDO userDO = sysUserMapper.selectById(uuid);
        if (userDO == null) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 查询用户角色列表
        List<String> roleKeys = sysUserRoleMapper.selectRoleKeysByUserUuid(uuid);

        FindUserDetailRspVO detailVO = FindUserDetailRspVO.builder()
                .uuid(userDO.getUuid())
                .username(userDO.getUserName())
                .nickname(userDO.getNickName())
                .avatar(userDO.getAvatar())
                .location(userDO.getLocation())
                .email(userDO.getEmail())
                .gender(userDO.getGender())
                .remark(userDO.getRemark())
                .occupation(userDO.getOccupation())
                .source(userDO.getSource())
                .state(userDO.getState())
                .loginIp(userDO.getLoginIp())
                .createTime(userDO.getCreateTime())
                .updateTime(userDO.getUpdateTime())
                .roles(roleKeys)
                .build();

        return Result.success(detailVO);
    }

    /**
     * 新增用户。
     *
     * @param reqVO 新增用户请求
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result addUser(AddUserReqVO reqVO) {
        // 检查用户名是否已存在
        SysUserDO existUser = sysUserMapper.findByUsername(reqVO.getUsername());
        if (existUser != null) {
            throw new BizException(ResultCodeEnum.USER_NAME_ALREADY_EXISTS);
        }

        // 检查邮箱是否已存在
        SysUserAuthDO existEmail = sysUserAuthMapper.findByEmail(reqVO.getEmail());
        if (existEmail != null) {
            throw new BizException(ResultCodeEnum.EMAIL_ALREADY_EXISTS);
        }

        // 创建用户
        SysUserDO userDO = SysUserDO.builder()
                .userName(reqVO.getUsername())
                .nickName(reqVO.getNickname() != null ? reqVO.getNickname() : reqVO.getUsername())
                .email(reqVO.getEmail())
                .gender(reqVO.getGender())
                .remark(reqVO.getRemark())
                .source("ADMIN_CREATE")
                .state(0)
                .isDeleted(0)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        sysUserMapper.insert(userDO);

        // 创建用户认证信息（密码加密存储）
        SysUserAuthDO userAuthDO = SysUserAuthDO.builder()
                .userUuid(userDO.getUuid())
                .authType("EMAIL")
                .authId(reqVO.getEmail())
                .credential(encoder.encode(reqVO.getPassword()))
                .createTime(LocalDateTime.now())
                .isDeleted(0)
                .build();
        sysUserAuthMapper.insert(userAuthDO);

        // 分配默认角色（READER）
        SysUserRoleDO userRoleDO = SysUserRoleDO.builder()
                .userUuid(userDO.getUuid())
                .roleKey(RoleEnum.READER.getRoleKey())
                .createTime(LocalDateTime.now())
                .isDeleted(0)
                .build();
        sysUserRoleMapper.insert(userRoleDO);

        return Result.success();
    }

    /**
     * 更新用户。
     *
     * @param reqVO 更新用户请求
     * @return 响应参数工具类
     */
    @Override
    public Result updateUser(UpdateUserReqVO reqVO) {
        SysUserDO userDO = sysUserMapper.selectById(reqVO.getUuid());
        if (userDO == null) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 如果修改了用户名，检查是否已存在
        if (StrUtil.isNotBlank(reqVO.getUsername()) && !reqVO.getUsername().equals(userDO.getUserName())) {
            SysUserDO existUser = sysUserMapper.findByUsername(reqVO.getUsername());
            if (existUser != null) {
                throw new BizException(ResultCodeEnum.USER_NAME_ALREADY_EXISTS);
            }
            userDO.setUserName(reqVO.getUsername());
        }

        if (StrUtil.isNotBlank(reqVO.getNickname())) {
            userDO.setNickName(reqVO.getNickname());
        }
        if (StrUtil.isNotBlank(reqVO.getEmail())) {
            userDO.setEmail(reqVO.getEmail());
        }
        if (StrUtil.isNotBlank(reqVO.getGender())) {
            userDO.setGender(reqVO.getGender());
        }
        if (StrUtil.isNotBlank(reqVO.getRemark())) {
            userDO.setRemark(reqVO.getRemark());
        }
        if (StrUtil.isNotBlank(reqVO.getOccupation())) {
            userDO.setOccupation(reqVO.getOccupation());
        }
        if (StrUtil.isNotBlank(reqVO.getLocation())) {
            userDO.setLocation(reqVO.getLocation());
        }
        userDO.setUpdateTime(LocalDateTime.now());

        sysUserMapper.updateById(userDO);

        return Result.success();
    }

    /**
     * 删除用户（逻辑删除）。
     *
     * @param reqVO 删除用户请求
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteUser(DeleteUserReqVO reqVO) {
        SysUserDO userDO = sysUserMapper.selectById(reqVO.getUuid());
        if (userDO == null) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 逻辑删除用户
        userDO.setIsDeleted(1);
        userDO.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(userDO);

        // 逻辑删除用户认证信息
        LambdaQueryWrapper<SysUserAuthDO> authWrapper = new LambdaQueryWrapper<SysUserAuthDO>()
                .eq(SysUserAuthDO::getUserUuid, reqVO.getUuid())
                .eq(SysUserAuthDO::getIsDeleted, 0);
        SysUserAuthDO userAuthDO = sysUserAuthMapper.selectOne(authWrapper);
        if (userAuthDO != null) {
            userAuthDO.setIsDeleted(1);
            sysUserAuthMapper.updateById(userAuthDO);
        }

        // 逻辑删除用户角色关联
        LambdaQueryWrapper<SysUserRoleDO> roleWrapper = new LambdaQueryWrapper<SysUserRoleDO>()
                .eq(SysUserRoleDO::getUserUuid, reqVO.getUuid())
                .eq(SysUserRoleDO::getIsDeleted, 0);
        List<SysUserRoleDO> userRoles = sysUserRoleMapper.selectList(roleWrapper);
        for (SysUserRoleDO userRole : userRoles) {
            userRole.setIsDeleted(1);
            sysUserRoleMapper.updateById(userRole);
        }

        return Result.success();
    }

    /**
     * 更新用户状态（冻结/解冻）。
     *
     * @param reqVO 更新用户状态请求（冻结/解冻）
     * @return 响应参数工具类
     */
    @Override
    public Result updateUserState(UpdateUserStateReqVO reqVO) {
        SysUserDO userDO = sysUserMapper.selectById(reqVO.getUuid());
        if (userDO == null) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 状态只能是 0（正常）或 1（冻结）
        if (reqVO.getState() != StateEnum.NORMAL.getCode() && reqVO.getState() != StateEnum.FREEZE.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR);
        }

        userDO.setState(reqVO.getState());
        userDO.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(userDO);

        return Result.success();
    }

    /**
     * 管理员重置指定用户密码为随机临时密码，并强制使该用户现有会话失效。
     *
     * @param reqVO 管理员重置用户密码请求
     * @return 包含重置后临时密码的响应结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result resetUserPassword(ResetUserPasswordReqVO reqVO) {
        String targetUuid = reqVO.getUuid();
        SysUserDO userDO = sysUserMapper.selectById(targetUuid);
        if (userDO == null || !Integer.valueOf(0).equals(userDO.getIsDeleted())) {
            log.warn("管理员重置用户密码失败，目标用户不存在或已删除，targetUuid: {}", targetUuid);
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        SysUserAuthDO emailAuth = sysUserAuthMapper.findByUserUuidAndAuthType(targetUuid, AuthType.EMAIL.name());
        if (emailAuth == null || !Integer.valueOf(0).equals(emailAuth.getIsDeleted())) {
            log.warn("管理员重置用户密码失败，目标用户未配置邮箱密码认证，targetUuid: {}", targetUuid);
            throw new BizException(ResultCodeEnum.PASSWORD_AUTH_NOT_FOUND);
        }

        String operatorUuid = StpUtil.getLoginIdAsString();
        String temporaryPassword = generateTemporaryPassword();


        emailAuth.setCredential(encoder.encode(temporaryPassword));
        sysUserAuthMapper.updateById(emailAuth);

        userDO.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(userDO);

        StpUtil.logout(targetUuid);
        log.info("管理员重置用户密码成功并已强制下线，operatorUuid: {}, targetUuid: {}", operatorUuid, targetUuid);

        ResetUserPasswordRspVO rspVO = ResetUserPasswordRspVO.builder()
                .uuid(userDO.getUuid())
                .username(userDO.getUserName())
                .temporaryPassword(temporaryPassword)
                .build();
        return Result.success(rspVO);
    }

    /**
     * 生成包含大小写字母和数字的 12 位随机临时密码，避免易混淆字符。
     *
     * @return 随机生成的临时明文密码
     */
    private String generateTemporaryPassword() {
        char[] chars = new char[TEMP_PASSWORD_LENGTH];
        chars[0] = TEMP_PASSWORD_UPPER.charAt(SECURE_RANDOM.nextInt(TEMP_PASSWORD_UPPER.length()));
        chars[1] = TEMP_PASSWORD_LOWER.charAt(SECURE_RANDOM.nextInt(TEMP_PASSWORD_LOWER.length()));
        chars[2] = TEMP_PASSWORD_DIGIT.charAt(SECURE_RANDOM.nextInt(TEMP_PASSWORD_DIGIT.length()));
        for (int i = 3; i < TEMP_PASSWORD_LENGTH; i++) {
            chars[i] = TEMP_PASSWORD_ALL.charAt(SECURE_RANDOM.nextInt(TEMP_PASSWORD_ALL.length()));
        }
        for (int i = chars.length - 1; i > 0; i--) {
            int swapIndex = SECURE_RANDOM.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[swapIndex];
            chars[swapIndex] = temp;
        }
        return new String(chars);
    }

    /**
     * 发送创作者邮箱换绑验证码。
     *
     * @param reqVO 创作者发送邮箱换绑验证码请求
     * @return 响应参数工具类
     */
    @Override
    public Result sendCreatorEmailChangeCode(SendCreatorEmailCodeReqVO reqVO) {
        String loginId = StpUtil.getLoginIdAsString();
        SysUserDO userDO = sysUserMapper.selectById(loginId);
        if (userDO == null) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        String email = reqVO.getEmail();
        if (email.equals(userDO.getEmail())) {
            throw new BizException(ResultCodeEnum.EMAIL_UNCHANGED);
        }

        SysUserAuthDO existEmail = sysUserAuthMapper.findByEmail(email);
        if (existEmail != null && !loginId.equals(existEmail.getUserUuid())) {
            throw new BizException(ResultCodeEnum.EMAIL_ALREADY_EXISTS);
        }

        String codeKey = RedisKeyConstants.buildEmailChangeCodeKey(loginId, email);
        String sendLockKey = RedisKeyConstants.buildEmailChangeSendLockKey(loginId, email);
        if (redisUtil.hasKey(sendLockKey)) {
            throw new BizException(ResultCodeEnum.EMAIL_CODE_SEND_TOO_FREQUENTLY);
        }

        String code = RandomUtil.randomNumbers(6);
        redisUtil.set(codeKey, code, 5, TimeUnit.MINUTES);
        redisUtil.set(sendLockKey, true, 60, TimeUnit.SECONDS);
        String content = "【终端旁的碎语】邮箱换绑验证码为：" + code + "，五分钟内有效，请勿泄露给其他人。";
        if (!mailUtil.sendHtml(email, "邮箱换绑验证码—终端旁的碎语", content)) {
            redisUtil.delete(codeKey);
            redisUtil.delete(sendLockKey);
            throw new BizException(ResultCodeEnum.EMAIL_SEND_FAILED);
        }

        return Result.success();
    }

    /**
     * 创作者修改用户信息。
     *
     * @param reqVO 创作者修改用户信息请求
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateCreatorUser(CreatorUpdateUserReqVO reqVO) {
        String loginId = StpUtil.getLoginIdAsString();
        SysUserDO userDO = sysUserMapper.selectById(loginId);
        if (userDO == null) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        String email = reqVO.getEmail();
        String emailCodeKey = null;
        if (!email.equals(userDO.getEmail())) {
            SysUserAuthDO existEmail = sysUserAuthMapper.findByEmail(email);
            if (existEmail != null && !loginId.equals(existEmail.getUserUuid())) {
                throw new BizException(ResultCodeEnum.EMAIL_ALREADY_EXISTS);
            }

            emailCodeKey = RedisKeyConstants.buildEmailChangeCodeKey(loginId, email);
            String emailCode = (String) redisUtil.get(emailCodeKey);
            if (StrUtil.isBlank(emailCode) || !emailCode.equals(reqVO.getEmailCode())) {
                throw new BizException(ResultCodeEnum.CODE_EXPIRE);
            }

            SysUserAuthDO emailAuth = sysUserAuthMapper.findByUserUuidAndAuthType(loginId, AuthType.EMAIL.name());
            if (emailAuth == null || !Integer.valueOf(0).equals(emailAuth.getIsDeleted())) {
                throw new BizException(ResultCodeEnum.PASSWORD_AUTH_NOT_FOUND);
            }
            emailAuth.setAuthId(email);
            sysUserAuthMapper.updateById(emailAuth);
        }

        userDO.setEmail(email);
        if (StrUtil.isNotBlank(reqVO.getNickName())) {
            userDO.setNickName(reqVO.getNickName());
        }
        if (StrUtil.isNotBlank(reqVO.getAvatar())) {
            userDO.setAvatar(reqVO.getAvatar());
        }
        if (StrUtil.isNotBlank(reqVO.getGender())) {
            userDO.setGender(reqVO.getGender());
        }
        if (StrUtil.isNotBlank(reqVO.getRemark())) {
            userDO.setRemark(reqVO.getRemark());
        }
        if (StrUtil.isNotBlank(reqVO.getOccupation())) {
            userDO.setOccupation(reqVO.getOccupation());
        }
        userDO.setUpdateTime(LocalDateTime.now());

        sysUserMapper.updateById(userDO);
        if (emailCodeKey != null) {
            redisUtil.delete(emailCodeKey);
            redisUtil.delete(RedisKeyConstants.buildEmailChangeSendLockKey(loginId, email));
        }

        return Result.success();
    }

    /**
     * 创作者修改密码。
     *
     * @param reqVO 创作者修改密码请求
     * @return 响应参数工具类
     */
    @Override
    public Result updateCreatorUserPassword(UpdateCreatorUserPasswordReqVO reqVO) {
        String loginId = StpUtil.getLoginIdAsString();
        SysUserAuthDO emailAuth = sysUserAuthMapper.findByUserUuidAndAuthType(loginId, AuthType.EMAIL.name());
        if (emailAuth == null || !Integer.valueOf(0).equals(emailAuth.getIsDeleted())) {
            throw new BizException(ResultCodeEnum.PASSWORD_AUTH_NOT_FOUND);
        }

        if (!encoder.matches(reqVO.getOldPassword(), emailAuth.getCredential())) {
            throw new BizException(ResultCodeEnum.OLD_PASSWORD_ERROR);
        }
        if (!reqVO.getNewPassword().equals(reqVO.getConfirmPassword())) {
            throw new BizException(ResultCodeEnum.PASSWORD_CONFIRM_ERROR);
        }

        emailAuth.setCredential(encoder.encode(reqVO.getNewPassword()));
        sysUserAuthMapper.updateById(emailAuth);
        StpUtil.logout();

        return Result.success();
    }
}
