package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.FriendLink.*;
import com.terminal.admin.service.AdminFriendLinkService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
@Api(tags = "Admin友链模块")
@SaCheckRole("ADMIN")
public class AdminFriendLinkController {

    @Autowired
    private AdminFriendLinkService friendLinkService;

    /**
     * 友链列表
     *
     * @param friendLinkPageListReqVO 入参
     * @return R
     */
    @PostMapping("/list")
    @ApiOperation(value = "友链列表")
    @ApiOperationLog(description = "友链列表")
    public Result list(@RequestBody @Validated FindFriendLinkPageListReqVO friendLinkPageListReqVO) {
        return friendLinkService.list(friendLinkPageListReqVO);
    }

    /**
     * 添加友链
     *
     * @param addFriendLinkReqVO 入参
     * @return R
     */
    @PostMapping("/addLink")
    @ApiOperation(value = "添加友链")
    @ApiOperationLog(description = "添加友链")
    public Result addLink(@RequestBody @Validated AddFriendLinkReqVO addFriendLinkReqVO) {
        return friendLinkService.addLink(addFriendLinkReqVO);
    }

    /**
     * 删除友链
     *
     * @param deleteFriendLinkReqVO 入参
     * @return R
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除友链")
    @ApiOperationLog(description = "删除友链")
    public Result delete(@RequestBody @Validated DeleteFriendLinkReqVO deleteFriendLinkReqVO) {
        return friendLinkService.delete(deleteFriendLinkReqVO);
    }

    /***
     * 修改友链
     * @param updateFriendLinkReqVO 入参
     * @return R
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新友链")
    @ApiOperationLog(description = "更新友链")
    public Result update(@RequestBody @Validated UpdateFriendLinkReqVO updateFriendLinkReqVO) {
        return friendLinkService.update(updateFriendLinkReqVO);
    }

    /**
     * 友链审核
     * @param auditFriendLinkReqVO R
     * @return R
     */
    @PostMapping("/audit")
    @ApiOperation(value = "友链审核")
    @ApiOperationLog(description = "友链审核")
    public Result audit(@RequestBody @Validated AuditFriendLinkReqVO auditFriendLinkReqVO) {
        return friendLinkService.audit(auditFriendLinkReqVO);
    }

}
