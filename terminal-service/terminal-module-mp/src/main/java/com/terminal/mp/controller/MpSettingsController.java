package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.service.MpSettingsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 小程序博客设置 Controller
 */
@RestController
@RequestMapping("/mp")
@Tag(name = "小程序-博客设置接口")
public class MpSettingsController {

    @Resource
    private MpSettingsService mpSettingsService;

    /**
     * 博客设置详情。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/settings/detail")
    @Operation(summary = "博客设置详情")
    public Result findDetail() {
        return mpSettingsService.findDetail();
    }
}
