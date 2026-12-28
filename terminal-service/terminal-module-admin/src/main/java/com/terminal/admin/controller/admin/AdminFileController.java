package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.terminal.admin.service.AdminFileService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传模块
 */

@RestController
@RequestMapping("/admin")
@Tag(name = "Admin 文件模块")
@SaCheckRole(value = {"ADMIN", "CREATOR"}, mode = SaMode.OR)
public class AdminFileController {

    @Autowired
    private AdminFileService adminFileService;

    /**
     * 文件上传。
     *
     * @param file 上传文件
     * @return 响应参数工具类
     */
    @PostMapping("/file/upload")
    @Operation(summary = "上传文件")
    @ApiOperationLog(description = "上传文件")
    @RateLimiter(key = "file:upload", time = 60, count = 20, failOpen = false)
    public Result uploadFile(@RequestParam MultipartFile file) {
        return adminFileService.uploadFile(file);
    }
}
