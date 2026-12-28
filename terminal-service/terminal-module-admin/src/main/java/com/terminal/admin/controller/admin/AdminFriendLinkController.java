package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.FriendLink.*;
import com.terminal.admin.service.AdminFriendLinkService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: Smile
 * @create: 26-4-8 17:50
 */
@RestController
@RequestMapping("/admin/Link")
@Tag(name = "Admin友链模块")
@SaCheckRole("ADMIN")
public class AdminFriendLinkController {

    @Autowired
    private AdminFriendLinkService friendLinkService;

    /**
     * 友链列表。
     *
     * @param friendLinkPageListReqVO 查询友链分页数据入参 VO
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "友链列表")
    @ApiOperationLog(description = "友链列表")
    public Result list(@RequestBody @Validated FindFriendLinkPageListReqVO friendLinkPageListReqVO) {
        return friendLinkService.list(friendLinkPageListReqVO);
    }

    /**
     * 添加友链。
     *
     * @param addFriendLinkReqVO 添加友链入参VO
     * @return 响应参数工具类
     */
    @PostMapping("/addLink")
    @Operation(summary = "添加友链")
    @ApiOperationLog(description = "添加友链")
    public Result addLink(@RequestBody @Validated AddFriendLinkReqVO addFriendLinkReqVO) {
        return friendLinkService.addLink(addFriendLinkReqVO);
    }

    /**
     * 删除友链。
     *
     * @param deleteFriendLinkReqVO 删除友链入参VO
     * @return 响应参数工具类
     */
    @PostMapping("/delete")
    @Operation(summary = "删除友链")
    @ApiOperationLog(description = "删除友链")
    public Result delete(@RequestBody @Validated DeleteFriendLinkReqVO deleteFriendLinkReqVO) {
        return friendLinkService.delete(deleteFriendLinkReqVO);
    }

    /**
     * 修改友链。
     *
     * @param updateFriendLinkReqVO 更新友链入参VO
     * @return 响应参数工具类
     */
    @PostMapping("/update")
    @Operation(summary = "更新友链")
    @ApiOperationLog(description = "更新友链")
    public Result update(@RequestBody @Validated UpdateFriendLinkReqVO updateFriendLinkReqVO) {
        return friendLinkService.update(updateFriendLinkReqVO);
    }

    /**
     * 友链审核。
     *
     * @param auditFriendLinkReqVO 友链审核请求
     * @return 响应参数工具类
     */
    @PostMapping("/audit")
    @Operation(summary = "友链审核")
    @ApiOperationLog(description = "友链审核")
    public Result audit(@RequestBody @Validated AuditFriendLinkReqVO auditFriendLinkReqVO) {
        return friendLinkService.audit(auditFriendLinkReqVO);
    }

}
