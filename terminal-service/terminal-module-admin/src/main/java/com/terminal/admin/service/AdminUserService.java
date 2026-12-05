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
     * 获取当前登录用户信息。
     *
     * @return 响应参数工具类
     */
    Result findUserInfo();

    /**
     * 用户分页列表。
     *
     * @param reqVO 用户分页查询请求
     * @return 分页查询响应参数工具类
     */
    PageResult findUserPageList(FindUserPageListReqVO reqVO);

    /**
     * 用户详情。
     *
     * @param uuid 用户UUID
     * @return 响应参数工具类
     */
    Result findUserDetail(String uuid);

    /**
     * 新增用户。
     *
     * @param reqVO 新增用户请求
     * @return 响应参数工具类
     */
    Result addUser(AddUserReqVO reqVO);

    /**
     * 更新用户。
     *
     * @param reqVO 更新用户请求
     * @return 响应参数工具类
     */
    Result updateUser(UpdateUserReqVO reqVO);

    /**
     * 删除用户。
     *
     * @param reqVO 删除用户请求
     * @return 响应参数工具类
     */
    Result deleteUser(DeleteUserReqVO reqVO);

    /**
     * 更新用户状态（冻结/解冻）。
     *
     * @param reqVO 更新用户状态请求（冻结/解冻）
     * @return 响应参数工具类
     */
    Result updateUserState(UpdateUserStateReqVO reqVO);

    /**
     * 发送创作者邮箱换绑验证码。
     *
     * @param reqVO 创作者发送邮箱换绑验证码请求
     * @return 响应参数工具类
     */
    Result sendCreatorEmailChangeCode(SendCreatorEmailCodeReqVO reqVO);

    /**
     * 创作者修改用户信息。
     *
     * @param reqVO 创作者修改用户信息请求
     * @return 响应参数工具类
     */
    Result updateCreatorUser(CreatorUpdateUserReqVO reqVO);

    /**
     * 创作者修改密码。
     *
     * @param reqVO 创作者修改密码请求
     * @return 响应参数工具类
     */
    Result updateCreatorUserPassword(UpdateCreatorUserPasswordReqVO reqVO);

    /**
     * 管理员重置指定用户密码为随机临时密码并强制下线。
     *
     * @param reqVO 管理员重置用户密码请求
     * @return 包含重置后临时密码的响应结果
     */
    Result resetUserPassword(ResetUserPasswordReqVO reqVO);
}
