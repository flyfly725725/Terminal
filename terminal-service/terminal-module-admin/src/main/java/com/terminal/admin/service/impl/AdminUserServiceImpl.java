package com.terminal.admin.service.impl;

import com.terminal.admin.model.vo.user.FindUserInfoRspVO;
import com.terminal.admin.model.vo.user.UpdateAdminUserPasswordReqVO;
import com.terminal.admin.service.AdminUserService;
import com.terminal.common.domain.mapper.UserMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * ClassName: AdminUserServiceImpl
 * Package: com.terminal.weblog.admin.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-6-25 21:42
 * @Version 1.0
 */

@Service
public class AdminUserServiceImpl implements AdminUserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;


    /**
     * 修改用户密码
     *
     * @param adminUserPasswordReqVO
     * @return R
     */
    @Override
    public Result updatePassword(UpdateAdminUserPasswordReqVO adminUserPasswordReqVO) {

        //获取用户名和密码
        String username = adminUserPasswordReqVO.getUsername();
        String password = adminUserPasswordReqVO.getPassword();

        //加密后的密码
        String encode = passwordEncoder.encode(password);

        int count = userMapper.UpdateAdminUserPasswordReqVO(username, encode);

        return count == 1 ? Result.success() : Result.error(ResultCodeEnum.USERNAME_NOT_FOUND);
    }

    /**
     * 获取当前登录用户信息
     *
     * @return R
     */
    @Override
    public Result findUserInfo() {

        // 获取存储在 ThreadLocal 中的用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String name = authentication.getName();

        return Result.success(FindUserInfoRspVO.builder().username(name).build());
    }
}
