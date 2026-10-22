package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.service.BlogSettingsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: SettingsController
 * Package: com.terminal.weblog.web.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-21 20:49
 * @Version 1.0
 */

@RestController
@RequestMapping("/blog/settings")
@Api(tags = "博客设置")
public class SettingsController {


    @Autowired
    private BlogSettingsService blogSettingsService;

    /**
     * 前台获取博客详情。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/detail")
    @ApiOperation(value = "前台获取博客详情")
    @ApiOperationLog(description = "前台获取博客详情")
    @RateLimiter(key = "blog:settings:detail", time = 60, count = 120)
    public Result findDetail() {
        return blogSettingsService.findDetail();
    }
}
