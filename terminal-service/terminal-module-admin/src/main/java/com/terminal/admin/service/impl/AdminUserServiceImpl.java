package com.terminal.admin.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.terminal.admin.model.vo.user.FindUserInfoRspVO;
import com.terminal.admin.service.AdminUserService;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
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
    private SysUserMapper sysUserMapper;


    /**
     * 获取当前登录用户信息
     *
     * @return R
     */
    @Override
    public Result findUserInfo() {

        String loginId = StpUtil.getLoginIdAsString();
        SysUserDO userDO = sysUserMapper.selectById(loginId);

        FindUserInfoRspVO userInfoRspVO = FindUserInfoRspVO.builder()
                .username(userDO.getUsername())
                .email(userDO.getEmail())
                .build();
        return Result.success(userInfoRspVO);
    }
}
