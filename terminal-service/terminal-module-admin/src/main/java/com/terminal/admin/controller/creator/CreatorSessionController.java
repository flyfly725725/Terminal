package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.terminal.admin.model.vo.session.FindOnlineSessionRspVO;
import com.terminal.admin.model.vo.session.KickoutMySessionReqVO;
import com.terminal.admin.service.OnlineSessionService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 当前账号的登录设备管理接口。
 */
@RestController
@RequestMapping("/creator/session")
@Tag(name = "个人登录设备")
@SaCheckLogin
@RequiredArgsConstructor
public class CreatorSessionController {

    private final OnlineSessionService sessionService;

    /**
     * 展示当前账号的登录设备，并把当前设备置于首位。
     */
    @PostMapping("/list")
    @Operation(summary = "查询我的登录设备")
    @ApiOperationLog(description = "查询我的登录设备", logResult = false)
    public Result<List<FindOnlineSessionRspVO>> findMySessionList() {
        return Result.success(sessionService.findMySessionList());
    }

    /**
     * 下线当前账号指定的其他登录设备。
     */
    @PostMapping("/kickout")
    @Operation(summary = "下线我的登录设备")
    @ApiOperationLog(description = "下线我的登录设备")
    public Result<Void> kickoutMySession(@RequestBody @Valid KickoutMySessionReqVO request) {
        sessionService.kickoutMySession(request.getSessionKey());
        return Result.success();
    }

    /**
     * 保留当前设备并返回其他已下线设备的数量。
     */
    @PostMapping("/kickout-others")
    @Operation(summary = "下线其他全部登录设备")
    @ApiOperationLog(description = "下线其他全部登录设备")
    public Result<Integer> kickoutMyOtherSessions() {
        return Result.success(sessionService.kickoutMyOtherSessions());
    }
}
