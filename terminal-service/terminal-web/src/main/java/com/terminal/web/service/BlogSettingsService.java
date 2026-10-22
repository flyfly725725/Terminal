package com.terminal.web.service;

import com.terminal.common.utils.Result;

/**
 * ClassName: BlogSettingsService
 * Package: com.terminal.weblog.web.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-21 20:52
 * @Version 1.0
 */
public interface BlogSettingsService {

    /**
     * 获取博客设置详情。
     *
     * @return 响应参数工具类
     */
    Result findDetail();
}
