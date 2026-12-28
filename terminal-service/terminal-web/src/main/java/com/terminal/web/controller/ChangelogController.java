package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.PageResult;
import com.terminal.web.model.vo.changelog.FindChangelogPageListReqVO;
import com.terminal.web.model.vo.changelog.FindChangelogPageListRspVO;
import com.terminal.web.service.ChangelogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 站点更新日志公开查询接口。
 */
@RestController
@RequestMapping("/changelog")
@Tag(name = "站点更新日志")
@RequiredArgsConstructor
public class ChangelogController {

    private final ChangelogService changelogService;

    /**
     * 读取已发布版本，供站点更新日志按类型分页展示。
     *
     * @param request 前台更新日志分页查询
     * @return 公开更新日志及分页信息
     */
    @PostMapping("/list")
    @Operation(summary = "获取站点更新日志")
    @ApiOperationLog(description = "获取站点更新日志", logResult = false)
    @RateLimiter(key = "changelog:list", time = 60, count = 60)
    public PageResult<FindChangelogPageListRspVO> findChangelogPageList(
            @RequestBody @Validated FindChangelogPageListReqVO request) {
        return changelogService.findChangelogPageList(request);
    }
}
