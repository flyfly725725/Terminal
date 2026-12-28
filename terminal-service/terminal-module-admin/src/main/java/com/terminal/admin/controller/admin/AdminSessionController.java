package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.session.FindOnlineSessionPageListReqVO;
import com.terminal.admin.model.vo.session.FindOnlineSessionRspVO;
import com.terminal.admin.model.vo.session.FindOnlineSessionSummaryRspVO;
import com.terminal.admin.model.vo.session.KickoutSessionReqVO;
import com.terminal.admin.model.vo.session.KickoutUserSessionReqVO;
import com.terminal.admin.service.OnlineSessionService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * 后台管理员的在线会话管理接口。
 */
@RestController
@RequestMapping("/admin/session")
@Tag(name = "后台在线会话")
@SaCheckRole("ADMIN")
@RequiredArgsConstructor
public class AdminSessionController {

    private final OnlineSessionService sessionService;

    /**
     * 按账号和登录设备条件分页查询有效会话。
     */
    @PostMapping("/list")
    @Operation(summary = "查询在线会话")
    @ApiOperationLog(description = "查询在线会话", logResult = false)
    public PageResult<FindOnlineSessionRspVO> findOnlineSessionPageList(
            @RequestBody @Valid FindOnlineSessionPageListReqVO request) {
        return sessionService.findOnlineSessionPageList(request);
    }

    /**
     * 查询后台概览使用的在线会话和用户数量。
     */
    @PostMapping("/summary")
    @Operation(summary = "统计在线会话")
    @ApiOperationLog(description = "统计在线会话")
    public Result<FindOnlineSessionSummaryRspVO> findOnlineSessionSummary() {
        return Result.success(sessionService.findOnlineSessionSummary());
    }

    /**
     * 强制下线指定用户的单个设备。
     */
    @PostMapping("/kickout")
    @Operation(summary = "下线指定会话")
    @ApiOperationLog(description = "下线指定会话")
    public Result<Void> kickoutSession(@RequestBody @Valid KickoutSessionReqVO request) {
        sessionService.kickoutSession(request.getUserUuid(), request.getSessionKey());
        return Result.success();
    }

    /**
     * 批量下线指定用户的设备并返回下线数量。
     */
    @PostMapping("/kickout-user")
    @Operation(summary = "批量下线用户会话")
    @ApiOperationLog(description = "批量下线用户会话")
    public Result<Integer> kickoutUserSessions(@RequestBody @Valid KickoutUserSessionReqVO request) {
        return Result.success(sessionService.kickoutUserSessions(request.getUserUuid()));
    }
}
