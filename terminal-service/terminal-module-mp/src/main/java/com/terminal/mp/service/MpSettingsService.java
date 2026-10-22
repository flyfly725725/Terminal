package com.terminal.mp.service;

import com.terminal.common.utils.Result;

/**
 * 小程序博客设置 Service 接口
 */
public interface MpSettingsService {

    /**
     * 获取博客设置详情。
     *
     * @return 博客设置
     */
    Result findDetail();
}
