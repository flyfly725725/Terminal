package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.admin.model.vo.FriendLink.*;
import com.terminal.admin.service.AdminFriendLinkService;
import com.terminal.common.domain.entity.FriendLinkDO;
import com.terminal.common.domain.mapper.FriendLinkMapper;
import com.terminal.common.enums.link.LinkStatusEnum;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.utils.MailUtil;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * ClassName: AdminFriendLinkImpl
 * Package: com.terminal.admin.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 26-4-8 17:50
 * @Version 1.0
 */
@Service
@Slf4j
public class AdminFriendLinkImpl implements AdminFriendLinkService {

    @Autowired
    private FriendLinkMapper friendLinkMapper;

    @Autowired
    private MailUtil mailUtil;

    @Override
    public Result list(FindFriendLinkPageListReqVO friendLinkPageListReqVO) {
        String name = friendLinkPageListReqVO.getName();
        String url = friendLinkPageListReqVO.getUrl();
        Integer status = friendLinkPageListReqVO.getStatus();
        Long size = friendLinkPageListReqVO.getSize();
        Long current = friendLinkPageListReqVO.getCurrent();

        Page<FriendLinkDO> page = friendLinkMapper.selectPageList(size, current, name, url, status);
        return Result.success(page);
    }

    @Override
    public Result addLink(AddFriendLinkReqVO addFriendLinkReqVO) {
        LambdaQueryWrapper<FriendLinkDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FriendLinkDO::getName, addFriendLinkReqVO.getName()).or().eq(FriendLinkDO::getUrl, addFriendLinkReqVO.getUrl());
        Long count = friendLinkMapper.selectCount(wrapper);

        if (count > 0) {
            return Result.error(ResultCodeEnum.LINK_IS_EXIST);
        }

        FriendLinkDO linkDO = FriendLinkDO.builder()
                .name(addFriendLinkReqVO.getName())
                .url(addFriendLinkReqVO.getUrl())
                .logo(addFriendLinkReqVO.getLogo())
                .description(addFriendLinkReqVO.getDescription())
                .email(addFriendLinkReqVO.getEmail())
                .status(LinkStatusEnum.AUDIT_PASS.getStatus())
                .isDeleted(false)
                .createTime(LocalDateTime.now())
                .build();

        friendLinkMapper.insert(linkDO);
        return Result.success();
    }

    @Override
    public Result delete(DeleteFriendLinkReqVO deleteFriendLinkReqVO) {
        FriendLinkDO friendLinkDO = friendLinkMapper.selectById(deleteFriendLinkReqVO.getId());

        if (friendLinkDO == null) {
            return Result.error(ResultCodeEnum.LINK_NOT_FOUND);
        }
        friendLinkDO.setIsDeleted(true);
        friendLinkDO.setUpdateTime(LocalDateTime.now());
        friendLinkMapper.updateById(friendLinkDO);
        return Result.success();
    }

    @Override
    public Result update(UpdateFriendLinkReqVO updateFriendLinkReqVO) {
        FriendLinkDO friendLinkDO = friendLinkMapper.selectById(updateFriendLinkReqVO.getId());

        if (friendLinkDO == null) {
            return Result.error(ResultCodeEnum.LINK_NOT_FOUND);
        }

        BeanUtils.copyProperties(updateFriendLinkReqVO, friendLinkDO);
        friendLinkMapper.updateById(friendLinkDO);

        return Result.success();
    }

    @Override
    public Result audit(AuditFriendLinkReqVO auditFriendLinkReqVO) {
        FriendLinkDO friendLinkDO = friendLinkMapper.selectById(auditFriendLinkReqVO.getId());

        if (friendLinkDO == null) {
            return Result.error(ResultCodeEnum.LINK_NOT_FOUND);
        }

        String title = "终端旁的碎语——友链申请通知";
        String content = "";
        if (Objects.equals(auditFriendLinkReqVO.getStatus(), LinkStatusEnum.AUDIT_REJECT.getStatus())) {
            if (!StringUtils.hasText(auditFriendLinkReqVO.getReason())) {
                return Result.error(ResultCodeEnum.REASON_NOT_EXIST);
            }
            friendLinkDO.setReason(auditFriendLinkReqVO.getReason());
            friendLinkDO.setStatus(LinkStatusEnum.AUDIT_REJECT.getStatus());
            friendLinkDO.setUpdateTime(LocalDateTime.now());
            friendLinkMapper.updateById(friendLinkDO);

            // 发送邮件
            content = "<p>你有一条友链申请被拒绝，拒绝理由为：<b style='color: red;'>" + auditFriendLinkReqVO.getReason() + "</b></p>";
            sendMail(friendLinkDO.getEmail(), title, content);
        } else {
            friendLinkDO.setStatus(LinkStatusEnum.AUDIT_PASS.getStatus());
            friendLinkDO.setUpdateTime(LocalDateTime.now());
            friendLinkMapper.updateById(friendLinkDO);

            content = "<p style='color: red;'>您的友链申请已通过！</p>";
            sendMail(friendLinkDO.getEmail(), title, content);
        }
        return Result.success();
    }

    @Async("asyncExecutor")
    public void sendMail(String to, String title, String content) {
        try {
            mailUtil.sendHtml(to, title, content);
            log.info("==> 邮件发送成功");
        } catch (Exception e) {
            log.error("==> 邮件发送异常", e);
        }
    }
}
