package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.service.MpSettingsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 小程序博客设置 Controller
 */
@RestController
@RequestMapping("/mp")
@Api(tags = "小程序-博客设置接口")
public class MpSettingsController {

    @Resource
    private MpSettingsService mpSettingsService;

    /**
     * 博客设置详情。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/settings/detail")
    @ApiOperation("博客设置详情")
    public Result findDetail() {
        return mpSettingsService.findDetail();
    }
}
