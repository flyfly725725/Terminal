package com.terminal.admin.service;

import com.terminal.admin.model.vo.feedback.AddFeedbackReqVO;
import com.terminal.admin.model.vo.feedback.DeleteFeedbackReqVO;
import com.terminal.admin.model.vo.feedback.FeedbackStatusSummaryRspVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackDetailReqVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackDetailRspVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackPageListReqVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackPageListRspVO;
import com.terminal.admin.model.vo.feedback.UpdateFeedbackStatusReqVO;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;

/**
 * 反馈中心业务服务
 */
public interface AdminFeedbackService {

    /**
     * 新增用户反馈。
     *
     * @param reqVO 新增反馈请求
     * @return 操作结果
     */
    Result<Void> addFeedback(AddFeedbackReqVO reqVO);

    /**
     * 查询全部未删除反馈分页数据。
     *
     * @param reqVO 反馈分页查询请求
     * @return 反馈分页数据
     */
    PageResult<FindFeedbackPageListRspVO> findFeedbackPageList(FindFeedbackPageListReqVO reqVO);

    /**
     * 查询反馈详情。
     *
     * @param reqVO 查询反馈详情请求
     * @return 反馈详情
     */
    Result<FindFeedbackDetailRspVO> findFeedbackDetail(FindFeedbackDetailReqVO reqVO);

    /**
     * 按权限逻辑删除反馈。
     *
     * @param reqVO 删除反馈请求
     * @return 操作结果
     */
    Result<Void> deleteFeedback(DeleteFeedbackReqVO reqVO);

    /**
     * 更新反馈处理状态。
     *
     * @param reqVO 更新反馈状态请求
     * @return 操作结果
     */
    Result<Void> updateFeedbackStatus(UpdateFeedbackStatusReqVO reqVO);

    /**
     * 查询反馈状态汇总。
     *
     * @return 状态汇总
     */
    Result<FeedbackStatusSummaryRspVO> findFeedbackStatusSummary();
}
