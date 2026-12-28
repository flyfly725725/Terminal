package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.feedback.DeleteFeedbackReqVO;
import com.terminal.admin.model.vo.feedback.AddFeedbackReqVO;
import com.terminal.admin.model.vo.feedback.FeedbackStatusSummaryRspVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackDetailReqVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackDetailRspVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackPageListReqVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackPageListRspVO;
import com.terminal.admin.model.vo.feedback.UpdateFeedbackStatusReqVO;
import com.terminal.admin.service.AdminFeedbackService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 管理员反馈处理接口
 */
@RestController
@RequestMapping("/admin/feedback")
@Tag(name = "管理员反馈处理")
@SaCheckRole("ADMIN")
public class AdminFeedbackController {

    @Resource
    private AdminFeedbackService adminFeedbackService;

    /**
     * 允许管理员与普通用户按同一规则提交反馈。
     *
     * @param reqVO 新增反馈请求
     * @return 操作结果
     */
    @PostMapping("/add")
    @Operation(summary = "管理员提交反馈")
    @ApiOperationLog(description = "管理员提交反馈")
    public Result<Void> addFeedback(@RequestBody @Validated AddFeedbackReqVO reqVO) {
        return adminFeedbackService.addFeedback(reqVO);
    }

    /**
     * 查询全部反馈。
     *
     * @param reqVO 反馈分页查询请求
     * @return 反馈分页数据
     */
    @PostMapping("/list")
    @Operation(summary = "查询全部反馈")
    @ApiOperationLog(description = "查询全部反馈")
    public PageResult<FindFeedbackPageListRspVO> findFeedbackPageList(
            @RequestBody @Validated FindFeedbackPageListReqVO reqVO) {
        return adminFeedbackService.findFeedbackPageList(reqVO);
    }

    /**
     * 查看反馈详情。
     *
     * @param reqVO 查询反馈详情请求
     * @return 反馈详情
     */
    @PostMapping("/detail")
    @Operation(summary = "查看反馈详情")
    @ApiOperationLog(description = "查看反馈详情")
    public Result<FindFeedbackDetailRspVO> findFeedbackDetail(
            @RequestBody @Validated FindFeedbackDetailReqVO reqVO) {
        return adminFeedbackService.findFeedbackDetail(reqVO);
    }

    /**
     * 更新反馈处理状态。
     *
     * @param reqVO 更新反馈状态请求
     * @return 操作结果
     */
    @PostMapping("/status/update")
    @Operation(summary = "更新反馈状态")
    @ApiOperationLog(description = "更新反馈状态")
    public Result<Void> updateFeedbackStatus(@RequestBody @Validated UpdateFeedbackStatusReqVO reqVO) {
        return adminFeedbackService.updateFeedbackStatus(reqVO);
    }

    /**
     * 删除反馈。
     *
     * @param reqVO 删除反馈请求
     * @return 操作结果
     */
    @PostMapping("/delete")
    @Operation(summary = "删除反馈")
    @ApiOperationLog(description = "删除反馈")
    public Result<Void> deleteFeedback(@RequestBody @Validated DeleteFeedbackReqVO reqVO) {
        return adminFeedbackService.deleteFeedback(reqVO);
    }

    /**
     * 查询反馈状态汇总。
     *
     * @return 状态汇总
     */
    @PostMapping("/status/sum")
    @Operation(summary = "查询反馈状态汇总")
    @ApiOperationLog(description = "查询反馈状态汇总")
    public Result<FeedbackStatusSummaryRspVO> findFeedbackStatusSummary() {
        return adminFeedbackService.findFeedbackStatusSummary();
    }
}
