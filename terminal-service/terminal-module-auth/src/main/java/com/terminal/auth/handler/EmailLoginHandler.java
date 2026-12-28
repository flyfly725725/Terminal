package com.terminal.auth.handler;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.RandomUtil;
import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.model.dto.RegisterDTO;
import com.terminal.auth.model.dto.ResetPasswordDTO;
import com.terminal.auth.model.dto.UpdatePasswordDTO;
import com.terminal.auth.model.vo.LoginUser;
import com.terminal.auth.service.PasswordService;
import com.terminal.auth.service.UserAuthService;
import com.terminal.auth.service.UserService;
import com.terminal.common.constant.RedisKeyConstants;
import com.terminal.common.domain.entity.SysUserAuthDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.entity.SysUserRoleDO;
import com.terminal.common.domain.mapper.SysUserRoleMapper;
import com.terminal.common.enums.ConstantEnum;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.RoleEnum;
import com.terminal.common.enums.auth.AuthType;
import com.terminal.common.enums.auth.SourceType;
import com.terminal.common.enums.auth.StateEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.IpUtil;
import com.terminal.common.utils.MailUtil;
import com.terminal.common.utils.RedisUtil;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author smile
 * @create 26-6-30 22:31
 */
@Slf4j
@Component
public class EmailLoginHandler implements LoginHandler {


    @Resource
    private UserAuthService userAuthService;

    @Resource
    private PasswordService passwordService;

    @Resource
    private UserService userService;

    @Resource
    private PasswordEncoder encoder;

    @Resource
    private MailUtil mailUtil;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 声明当前登录处理器支持的认证方式。
     *
     * @return 邮箱认证方式
     */
    @Override
    public AuthType support() {
        return AuthType.EMAIL;
    }

    /**
     * 登录。
     *
     * @param loginInfo 用户登录请求
     * @return 登录用户信息
     */
    @Override
    public LoginUser login(LoginRequest loginInfo) {

        // 校验邮箱是否存在
        SysUserAuthDO auth = userAuthService.findByEmail(loginInfo.getPrincipal());

        if (auth == null) {
            throw new BizException(ResultCodeEnum.USERNAME_NOT_FOUND);
        }

        //判断密码是否正确
        if (!passwordService.matches(loginInfo.getCredential(), auth.getCredential())) {
            throw new BizException(ResultCodeEnum.USERNAME_OR_PWD_ERROR);
        }

        //查询用户
        SysUserDO user = userService.getByUuid(auth.getUserUuid());

        if (!Objects.equals(StateEnum.NORMAL.getCode(), user.getState())){
            throw new BizException(ResultCodeEnum.USER_FREEZE);
        }

        //保存用户IP
        String ipAddress = IpUtil.getIpAddressOrUnknown(loginInfo.getRequest());
        if (!IpUtil.UNKNOWN_IP.equals(ipAddress)) {
            userService.updateLoginIp(user.getUuid(), ipAddress);
        }

        //返回用户信息
        return LoginUser.builder()
                .userUuid(user.getUuid())
                .nickname(user.getNickName())
                .build();
    }

    /**
     * 修改密码。
     *
     * @param updatePasswordDTO 修改密码参数
     * @return 响应参数工具类
     */
    @Override
    @Transactional
    public Result updatePassword(UpdatePasswordDTO updatePasswordDTO) {
        // 校验用户
        String email = updatePasswordDTO.getEmail();
        String password = updatePasswordDTO.getPassword();
        String rePassword = updatePasswordDTO.getRePassword();
        SysUserAuthDO auth = userAuthService.findByEmail(email);

        if (auth == null) {
            throw new BizException(ResultCodeEnum.USERNAME_NOT_FOUND);
        }

        //判断密码是否一致
        if (!password.equals(rePassword)) {
            throw new BizException(ResultCodeEnum.USERNAME_OR_PWD_ERROR);
        }

        //修改密码
        String encode = encoder.encode(password);
        auth.setCredential(encode);
        userAuthService.updateBypassWord(auth);

        //查询用户
        SysUserDO user = userService.getByUuid(auth.getUserUuid());

        //保存用户IP todo
        //String ipAddress = IpUtil.getIpAddress(loginInfo.getRequest());
        //userService.updateLoginIp(user.getUuid(), ipAddress);

        return Result.success();
    }

    /**
     * 注册。
     *
     * @param registerDto 用户注册参数
     * @return 响应参数工具类
     */
    @Override
    public Result register(RegisterDTO registerDto) {

        String code = registerDto.getCode();
        String email = registerDto.getEmail();
        String password = registerDto.getPassword();
        HttpServletRequest request = registerDto.getRequest();


        SysUserAuthDO auth = userAuthService.findByEmail(email);
        if (auth != null) {
            throw new BizException(ResultCodeEnum.USERNAME_EXIST);
        }

        //判断验证码是否过期
        Boolean hasKey = redisUtil.hasKey(RedisKeyConstants.buildEmailCodeKey(email));
        if (!hasKey) {
            throw new BizException(ResultCodeEnum.CODE_EXPIRE);
        }
        String redisCode = (String) redisUtil.get(RedisKeyConstants.buildEmailCodeKey(email));
        if (!code.equals(redisCode)) {
            throw new BizException(ResultCodeEnum.CODE_EXPIRE);
        }

        SysUserDO user = SysUserDO.builder()
                .email(email)
                .userName("碎语用户-" + RandomUtil.randomNumbers(6))
                .nickName(email)
                .avatar("https://minio.byfly.top/blog/efe919b46b7e49a987a9265d6bd18fb6.png")
                .gender("未知")
                .location("未知")
                .state(0)
                .source(SourceType.EMAIL.name())
                .loginIp(IpUtil.getIpAddress(request))
                .isDeleted(0)
                .createTime(LocalDateTime.now())
                .build();

        userService.insert(user);

        auth = SysUserAuthDO.builder()
                .userUuid(user.getUuid())
                .authId(email)
                .authType(AuthType.EMAIL.name())
                .credential(encoder.encode(password))
                .createTime(LocalDateTime.now())
                .isDeleted(0)
                .build();
        userAuthService.insert(auth);

        //角色表插入数据，默认为普通用户
        SysUserRoleDO userRole = SysUserRoleDO.builder()
                .userUuid(user.getUuid())
                .roleKey(RoleEnum.READER.getRoleKey())
                .createTime(LocalDateTime.now())
                .isDeleted(ConstantEnum.DATABASE_NOT_DELETE.getCode())
                .build();
        sysUserRoleMapper.insert(userRole);
        return Result.success();
    }

    /**
     * 向指定邮箱发送验证码，并在 Redis 中设置有效期以限制重复发送。
     *
     * @param email 邮箱
     * @return 响应参数工具类
     */
    @Override
    public Result sendCode(String email) {

        Boolean hasKey = redisUtil.hasKey(RedisKeyConstants.buildEmailCodeKey(email));

        //判断验证码是否已存在
        if (hasKey) {
            throw new BizException(ResultCodeEnum.CODE_EXIST);
        }

        //生成随机验证码
        String code = RandomUtil.randomNumbers(6);

        //存储到redis 设置过期时间
        redisUtil.set(RedisKeyConstants.buildEmailCodeKey(email), code, 5, TimeUnit.MINUTES);

        //发送邮箱
        String content = "【终端旁的碎语】登录/注册账号验证码为："
                + code + "，五分钟内有效，请勿泄露给其他人。";
        mailUtil.sendHtml(email, "注册验证码—终端旁的碎语", content);

        return Result.success();
    }

    /**
     * 校验邮箱用户并发送重置密码验证码，在 Redis 中设置五分钟有效期以防重复发送。
     *
     * @param email 邮箱
     * @return 响应参数工具类
     */
    @Override
    public Result sendResetPasswordCode(String email) {
        String normalizedEmail = email == null ? "" : email.trim();
        SysUserAuthDO auth = userAuthService.findByEmail(normalizedEmail);
        if (auth == null) {
            log.warn("发送重置密码验证码失败，邮箱未注册: {}", normalizedEmail);
            throw new BizException(ResultCodeEnum.USERNAME_NOT_FOUND);
        }

        SysUserDO user = userService.getByUuid(auth.getUserUuid());
        if (user == null) {
            log.warn("发送重置密码验证码失败，用户记录不存在: {}", auth.getUserUuid());
            throw new BizException(ResultCodeEnum.USERNAME_NOT_FOUND);
        }
        if (!Objects.equals(StateEnum.NORMAL.getCode(), user.getState())) {
            log.warn("发送重置密码验证码失败，用户已被冻结: {}", auth.getUserUuid());
            throw new BizException(ResultCodeEnum.USER_FREEZE);
        }

        String codeKey = RedisKeyConstants.buildEmailResetPasswordCodeKey(normalizedEmail);
        if (Boolean.TRUE.equals(redisUtil.hasKey(codeKey))) {
            throw new BizException(ResultCodeEnum.CODE_EXIST);
        }

        String code = RandomUtil.randomNumbers(6);
        redisUtil.set(codeKey, code, 5, TimeUnit.MINUTES);

        String content = "【终端旁的碎语】您正在重置登录密码，验证码为："
                + code + "，五分钟内有效，请勿泄露给其他人。";
        if (!mailUtil.sendHtml(normalizedEmail, "密码重置验证码—终端旁的碎语", content)) {
            redisUtil.delete(codeKey);
            log.error("发送重置密码验证码邮件失败: {}", normalizedEmail);
            throw new BizException(ResultCodeEnum.EMAIL_SEND_FAILED);
        }

        log.info("已向邮箱发送重置密码验证码: {}", normalizedEmail);
        return Result.success();
    }

    /**
     * 校验重置密码验证码并更新邮箱登录密码，成功后清理验证码并注销旧会话。
     *
     * @param resetPasswordDTO 忘记密码重置参数
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result resetPassword(ResetPasswordDTO resetPasswordDTO) {
        String normalizedEmail = resetPasswordDTO.getEmail() == null ? "" : resetPasswordDTO.getEmail().trim();
        String code = resetPasswordDTO.getCode() == null ? "" : resetPasswordDTO.getCode().trim();
        String password = resetPasswordDTO.getPassword();

        SysUserAuthDO auth = userAuthService.findByEmail(normalizedEmail);
        if (auth == null) {
            log.warn("重置密码失败，邮箱未注册: {}", normalizedEmail);
            throw new BizException(ResultCodeEnum.USERNAME_NOT_FOUND);
        }

        SysUserDO user = userService.getByUuid(auth.getUserUuid());
        if (user == null) {
            log.warn("重置密码失败，用户记录不存在: {}", auth.getUserUuid());
            throw new BizException(ResultCodeEnum.USERNAME_NOT_FOUND);
        }
        if (!Objects.equals(StateEnum.NORMAL.getCode(), user.getState())) {
            log.warn("重置密码失败，用户已被冻结: {}", auth.getUserUuid());
            throw new BizException(ResultCodeEnum.USER_FREEZE);
        }

        String codeKey = RedisKeyConstants.buildEmailResetPasswordCodeKey(normalizedEmail);
        Object cachedCode = redisUtil.get(codeKey);
        if (cachedCode == null || !code.equals(String.valueOf(cachedCode))) {
            throw new BizException(ResultCodeEnum.CODE_EXPIRE);
        }

        auth.setCredential(encoder.encode(password));
        userAuthService.updateBypassWord(auth);
        redisUtil.delete(codeKey);
        StpUtil.logout(auth.getUserUuid());

        log.info("用户通过邮箱验证码重置密码成功: {}", auth.getUserUuid());
        return Result.success();
    }
}
