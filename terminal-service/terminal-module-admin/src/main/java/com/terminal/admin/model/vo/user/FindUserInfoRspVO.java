package com.terminal.admin.model.vo.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: FindUserInfoRspVO
 * Package: com.terminal.weblog.admin.model.vo.user
 * Description:
 *
 * @Author: Smile
 * @Create: 25-6-26 20:19
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindUserInfoRspVO {

    /**
     * 用户名
     */
    private String nickName;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 性别
     */
    private String gender;

    /**
     * 备注
     */
    private String remark;

    /**
     * 职业
     */
    private String occupation;
}
