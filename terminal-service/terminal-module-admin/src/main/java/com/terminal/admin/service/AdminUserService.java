package com.terminal.admin.service;

import com.terminal.admin.model.vo.user.UpdateAdminUserPasswordReqVO;
import com.terminal.common.utils.Result;

/**
 * ClassName: AdminUserService
 * Package: com.terminal.weblog.admin.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-6-25 21:42
 * @Version 1.0
 */
public interface AdminUserService {

    /**
     * 修改用户密码
     * @param adminUserPasswordReqVO
     * @return
     */
    Result updatePassword(UpdateAdminUserPasswordReqVO adminUserPasswordReqVO);

    Result findUserInfo();
}
