package com.terminal.admin.service;

import com.terminal.admin.model.vo.user.*;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;

/**
 * ClassName: AdminUserService
 * Package: com.terminal.admin.service
 * Description: 后台用户管理服务
 *
 * @Author: Smile
 * @Create: 25-6-25 21:42
 * @Version 1.0
 */
public interface AdminUserService {

    /**
     * 获取当前登录用户信息
     */
    Result findUserInfo();

    /**
     * 用户分页列表
     */
    PageResult findUserPageList(FindUserPageListReqVO reqVO);

    /**
     * 用户详情
     */
    Result findUserDetail(String uuid);

    /**
     * 新增用户
     */
    Result addUser(AddUserReqVO reqVO);

    /**
     * 更新用户
     */
    Result updateUser(UpdateUserReqVO reqVO);

    /**
     * 删除用户
     */
    Result deleteUser(DeleteUserReqVO reqVO);

    /**
     * 更新用户状态（冻结/解冻）
     */
    Result updateUserState(UpdateUserStateReqVO reqVO);

    /**
     * 发送创作者邮箱换绑验证码
     */
    Result sendCreatorEmailChangeCode(SendCreatorEmailCodeReqVO reqVO);

    /**
     * 创作者修改用户信息
     */
    Result updateCreatorUser(CreatorUpdateUserReqVO reqVO);

    /**
     * 创作者修改密码
     */
    Result updateCreatorUserPassword(UpdateCreatorUserPasswordReqVO reqVO);
}
