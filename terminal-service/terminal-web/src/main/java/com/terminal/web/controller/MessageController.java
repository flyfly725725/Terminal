package com.terminal.web.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.message.MessageItemRspVO;
import com.terminal.web.model.vo.message.MessagePageReqVO;
import com.terminal.web.model.vo.message.MessageReadAllReqVO;
import com.terminal.web.model.vo.message.MessageReadReqVO;
import com.terminal.web.service.MessageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 当前用户站内消息接口。
 */
@RestController
@RequestMapping("/message")
@SaCheckLogin
@Tag(name = "站内消息")
public class MessageController {
    @Resource
    private MessageService messageService;

    /**
     * 查询头像通知入口所需的分类未读数。
     *
     * @return 头像通知入口所需的分类未读数结果
     */
    @PostMapping("/unread/summary")
    @Operation(summary = "查询消息未读数")
    @ApiOperationLog(description = "查询消息未读数")
    public Result<Map<String, Long>> findUnreadSummary() {
        return messageService.findUnreadSummary();
    }

    /**
     * 查询当前用户可见的消息分页。
     *
     * @param reqVO 当前用户消息分页筛选
     * @return 消息中心列表项
     */
    @PostMapping("/page")
    @Operation(summary = "查询消息列表")
    @ApiOperationLog(description = "查询消息列表")
    public PageResult<MessageItemRspVO> findPageList(@RequestBody @Validated MessagePageReqVO reqVO) {
        return messageService.findPageList(reqVO);
    }

    /**
     * 标记当前用户的一条消息为已读。
     *
     * @param reqVO 单条消息已读请求
     * @return 操作结果
     */
    @PostMapping("/read")
    @Operation(summary = "标记消息已读")
    @ApiOperationLog(description = "标记消息已读")
    public Result<Void> readMessage(@RequestBody @Validated MessageReadReqVO reqVO) {
        return messageService.readMessage(reqVO.getId());
    }

    /**
     * 标记当前用户指定分类的全部消息为已读。
     *
     * @param reqVO 当前用户分类消息已读请求
     * @return 操作结果
     */
    @PostMapping("/read/all")
    @Operation(summary = "标记分类消息已读")
    @ApiOperationLog(description = "标记分类消息已读")
    public Result<Void> readAll(@RequestBody MessageReadAllReqVO reqVO) {
        return messageService.readAll(reqVO.getCategory());
    }
}
