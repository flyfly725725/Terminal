package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.FriendLink.AddFriendLinkReqVO;
import com.terminal.web.service.FriendLinkService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: FriendLinkController
 * Package: com.terminal.web.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 26-4-8 15:38
 * @Version 1.0
 */

@RestController
@RequestMapping("/friendLink")
@Tag(name = "友链")
public class FriendLinkController {

    @Autowired
    FriendLinkService friendLinkService;

    /**
     * 获取友链。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "获取友链列表")
    @ApiOperationLog(description = "获取友链列表")
    @RateLimiter(key = "friend-link:list", time = 60, count = 120)
    public Result findFriendLinkList() {
        return friendLinkService.findFriendLinkList();
    }

    /**
     * 添加友链。
     *
     * @param addFriendLinkReqVO 添加分类VO
     * @return 响应参数工具类
     */
    @PostMapping("/addLink")
    @Operation(summary = "添加友链")
    @ApiOperationLog(description = "添加友链")
    @RateLimiter(key = "friend-link:add", time = 3600, count = 3, failOpen = false)
    public Result addLink(@RequestBody @Validated AddFriendLinkReqVO addFriendLinkReqVO) {
        return friendLinkService.addLink(addFriendLinkReqVO);
    }
}
