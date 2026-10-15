package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.admin.model.vo.feedback.AddFeedbackReqVO;
import com.terminal.admin.model.vo.feedback.DeleteFeedbackReqVO;
import com.terminal.admin.model.vo.feedback.FeedbackStatusSummaryRspVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackDetailReqVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackDetailRspVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackPageListReqVO;
import com.terminal.admin.model.vo.feedback.FindFeedbackPageListRspVO;
import com.terminal.admin.model.vo.feedback.UpdateFeedbackStatusReqVO;
import com.terminal.admin.service.AdminFeedbackService;
import com.terminal.admin.utils.PermissionUtil;
import com.terminal.common.domain.entity.FeedbackDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.FeedbackMapper;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.service.MessageWriteService;
import com.terminal.common.enums.ConstantEnum;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.feedback.FeedbackStatusEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 反馈中心业务实现
 */
@Service
public class AdminFeedbackServiceImpl implements AdminFeedbackService {

    @Resource
    private FeedbackMapper feedbackMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private PermissionUtil permissionUtil;

    @Resource
    private MessageWriteService messageWriteService;

    /**
     * 保存当前登录用户提交的 Markdown 反馈
     *
     * @param reqVO 新增请求
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> addFeedback(AddFeedbackReqVO reqVO) {
        LocalDateTime now = LocalDateTime.now();
        String userUuid = permissionUtil.getCurrentUserId();
        FeedbackDO feedback = FeedbackDO.builder()
                .userUuid(userUuid)
                .title(reqVO.getTitle().trim())
                .content(reqVO.getContent())
                .status(FeedbackStatusEnum.PENDING.getCode())
                .updateBy(userUuid)
                .createTime(now)
                .updateTime(now)
                .isDeleted(ConstantEnum.DATABASE_NOT_DELETE.getCode())
                .build();
        feedbackMapper.insert(feedback);
        messageWriteService.createFeedbackSubmitted(feedback);
        return Result.success();
    }

    /**
     * 查询全部未删除反馈并批量补充提交人和处理人昵称
     *
     * @param reqVO 分页查询请求
     * @return 反馈分页数据
     */
    @Override
    public PageResult<FindFeedbackPageListRspVO> findFeedbackPageList(FindFeedbackPageListReqVO reqVO) {
        Page<FeedbackDO> page = feedbackMapper.selectPageList(reqVO.getCurrent(), reqVO.getSize(), reqVO.getTitle(),
                reqVO.getStatus());
        Map<String, SysUserDO> userMap = findUserMap(page.getRecords().stream()
                .flatMap(feedback -> java.util.stream.Stream.of(feedback.getUserUuid(), feedback.getHandleBy()))
                .collect(Collectors.toList()));
        List<FindFeedbackPageListRspVO> data = page.getRecords().stream()
                .map(feedback -> buildPageVO(feedback, userMap))
                .collect(Collectors.toList());
        return PageResult.success(page, data);
    }

    /**
     * 查询反馈详情并渲染所需的权限信息
     *
     * @param reqVO 详情查询请求
     * @return 反馈详情
     */
    @Override
    public Result<FindFeedbackDetailRspVO> findFeedbackDetail(FindFeedbackDetailReqVO reqVO) {
        FeedbackDO feedback = findFeedback(reqVO.getId());
        Map<String, SysUserDO> userMap = findUserMap(Arrays.asList(feedback.getUserUuid(), feedback.getHandleBy()));
        return Result.success(buildDetailVO(feedback, userMap));
    }

    /**
     * 按管理员或本人待处理条件逻辑删除反馈
     *
     * @param reqVO 删除请求
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteFeedback(DeleteFeedbackReqVO reqVO) {
        FeedbackDO feedback = findFeedbackForUpdate(reqVO.getId());
        boolean ownerCanDelete = Objects.equals(feedback.getUserUuid(), permissionUtil.getCurrentUserId())
                && Objects.equals(feedback.getStatus(), FeedbackStatusEnum.PENDING.getCode());
        if (!permissionUtil.isAdmin() && !ownerCanDelete) {
            throw new BizException(ResultCodeEnum.FEEDBACK_DELETE_NOT_ALLOWED);
        }
        feedback.setIsDeleted(ConstantEnum.DATABASE_IS_DELETE.getCode());
        feedback.setUpdateBy(permissionUtil.getCurrentUserId());
        feedback.setUpdateTime(LocalDateTime.now());
        feedbackMapper.updateById(feedback);
        return Result.success();
    }

    /**
     * 更新反馈状态并记录管理员处理信息
     *
     * @param reqVO 状态更新请求
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateFeedbackStatus(UpdateFeedbackStatusReqVO reqVO) {
        if (!FeedbackStatusEnum.isValid(reqVO.getStatus())) {
            throw new BizException(ResultCodeEnum.FEEDBACK_STATUS_NOT_VALID);
        }
        FeedbackDO feedback = findFeedbackForUpdate(reqVO.getId());
        if (Objects.equals(feedback.getStatus(), reqVO.getStatus())) return Result.success();
        LocalDateTime now = LocalDateTime.now();
        feedback.setStatus(reqVO.getStatus());
        feedback.setUpdateBy(permissionUtil.getCurrentUserId());
        feedback.setUpdateTime(now);
        if (Objects.equals(reqVO.getStatus(), FeedbackStatusEnum.PENDING.getCode())) {
            feedback.setHandleBy(null);
            feedback.setHandleTime(null);
        } else {
            feedback.setHandleBy(permissionUtil.getCurrentUserId());
            feedback.setHandleTime(now);
        }
        feedbackMapper.update(null, Wrappers.<FeedbackDO>lambdaUpdate()
                .set(FeedbackDO::getStatus, feedback.getStatus())
                .set(FeedbackDO::getHandleBy, feedback.getHandleBy())
                .set(FeedbackDO::getHandleTime, feedback.getHandleTime())
                .set(FeedbackDO::getUpdateBy, feedback.getUpdateBy())
                .set(FeedbackDO::getUpdateTime, feedback.getUpdateTime())
                .eq(FeedbackDO::getId, feedback.getId())
                .eq(FeedbackDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode()));
        messageWriteService.createFeedbackStatusChanged(feedback, permissionUtil.getCurrentUserId());
        return Result.success();
    }

    /**
     * 汇总全部未删除反馈的处理状态
     *
     * @return 状态汇总
     */
    @Override
    public Result<FeedbackStatusSummaryRspVO> findFeedbackStatusSummary() {
        Long pending = feedbackMapper.selectStatusCount(FeedbackStatusEnum.PENDING.getCode());
        Long processing = feedbackMapper.selectStatusCount(FeedbackStatusEnum.PROCESSING.getCode());
        Long completed = feedbackMapper.selectStatusCount(FeedbackStatusEnum.COMPLETED.getCode());
        Long closed = feedbackMapper.selectStatusCount(FeedbackStatusEnum.CLOSED.getCode());
        FeedbackStatusSummaryRspVO summary = FeedbackStatusSummaryRspVO.builder()
                .total(pending + processing + completed + closed)
                .pending(pending)
                .processing(processing)
                .completed(completed)
                .closed(closed)
                .build();
        return Result.success(summary);
    }

    /**
     * 查询未删除反馈，不存在时统一抛出业务异常
     *
     * @param id 反馈 ID
     * @return 反馈实体
     */
    private FeedbackDO findFeedback(Long id) {
        FeedbackDO feedback = feedbackMapper.selectNotDeletedById(id);
        if (feedback == null) {
            throw new BizException(ResultCodeEnum.FEEDBACK_NOT_EXIST);
        }
        return feedback;
    }

    /**
     * 为互斥的删除和状态变更锁定仍有效的反馈。
     */
    private FeedbackDO findFeedbackForUpdate(Long id) {
        FeedbackDO feedback = feedbackMapper.selectNotDeletedForUpdate(id);
        if (feedback == null) throw new BizException(ResultCodeEnum.FEEDBACK_NOT_EXIST);
        return feedback;
    }

    /**
     * 批量读取反馈关联用户，避免列表循环查询
     *
     * @param userUuids 用户 UUID 列表
     * @return 用户映射
     */
    private Map<String, SysUserDO> findUserMap(List<String> userUuids) {
        List<String> distinctUuids = userUuids.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (distinctUuids.isEmpty()) {
            return Collections.emptyMap();
        }
        return sysUserMapper.selectBatchIds(distinctUuids).stream()
                .collect(Collectors.toMap(SysUserDO::getUuid, Function.identity(), (left, right) -> left));
    }

    /**
     * 组装反馈分页项
     *
     * @param feedback 反馈实体
     * @param userMap 用户映射
     * @return 分页响应
     */
    private FindFeedbackPageListRspVO buildPageVO(FeedbackDO feedback, Map<String, SysUserDO> userMap) {
        return FindFeedbackPageListRspVO.builder()
                .id(feedback.getId())
                .title(feedback.getTitle())
                .status(feedback.getStatus())
                .userUuid(feedback.getUserUuid())
                .submitterNickname(findNickname(userMap.get(feedback.getUserUuid())))
                .handlerNickname(findNickname(userMap.get(feedback.getHandleBy())))
                .createTime(feedback.getCreateTime())
                .updateTime(feedback.getUpdateTime())
                .handleTime(feedback.getHandleTime())
                .canDelete(canDelete(feedback))
                .build();
    }

    /**
     * 组装反馈详情
     *
     * @param feedback 反馈实体
     * @param userMap 用户映射
     * @return 详情响应
     */
    private FindFeedbackDetailRspVO buildDetailVO(FeedbackDO feedback, Map<String, SysUserDO> userMap) {
        return FindFeedbackDetailRspVO.builder()
                .id(feedback.getId())
                .title(feedback.getTitle())
                .content(feedback.getContent())
                .status(feedback.getStatus())
                .userUuid(feedback.getUserUuid())
                .submitterNickname(findNickname(userMap.get(feedback.getUserUuid())))
                .handlerNickname(findNickname(userMap.get(feedback.getHandleBy())))
                .createTime(feedback.getCreateTime())
                .updateTime(feedback.getUpdateTime())
                .handleTime(feedback.getHandleTime())
                .canDelete(canDelete(feedback))
                .build();
    }

    /**
     * 判断当前用户是否可以删除反馈
     *
     * @param feedback 反馈实体
     * @return 是否允许删除
     */
    private boolean canDelete(FeedbackDO feedback) {
        return permissionUtil.isAdmin()
                || (Objects.equals(feedback.getUserUuid(), permissionUtil.getCurrentUserId())
                && Objects.equals(feedback.getStatus(), FeedbackStatusEnum.PENDING.getCode()));
    }

    /**
     * 获取用户昵称并处理用户已删除场景
     *
     * @param user 用户实体
     * @return 展示昵称
     */
    private String findNickname(SysUserDO user) {
        return user == null ? "用户已删除" : user.getNickName();
    }
}
