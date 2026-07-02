package com.terminal.auth.handler;

import com.terminal.auth.model.dto.LoginRequest;
import com.terminal.auth.model.dto.UpdatePasswordDTO;
import com.terminal.auth.model.vo.LoginUser;
import com.terminal.auth.service.PasswordService;
import com.terminal.auth.service.UserAuthService;
import com.terminal.auth.service.UserService;
import com.terminal.common.domain.entity.SysUserAuthDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.auth.AuthType;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.IpUtil;
import com.terminal.common.utils.Result;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * @author smile
 * @create 26-6-30 22:31
 */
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

    @Override
    public AuthType support() {
        return AuthType.EMAIL;
    }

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

        //保存用户IP
        String ipAddress = IpUtil.getIpAddress(loginInfo.getRequest());
        userService.updateLoginIp(user.getUuid(), ipAddress);

        //返回用户信息
        return LoginUser.builder()
                .userUuid(user.getUuid())
                .nickname(user.getNickname())
                .build();
    }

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
}
