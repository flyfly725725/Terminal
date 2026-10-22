package com.terminal.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.terminal.common.domain.entity.FriendLinkDO;
import com.terminal.common.domain.mapper.FriendLinkMapper;
import com.terminal.common.enums.link.LinkStatusEnum;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.utils.MailUtil;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.FriendLink.AddFriendLinkReqVO;
import com.terminal.web.model.vo.FriendLink.FindFriendLinkListRspVO;
import com.terminal.web.service.FriendLinkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ClassName: FriendLinkServiceImpl
 * Package: com.terminal.web.service.impl
 * Description:
 */
@Service
@Slf4j
public class FriendLinkServiceImpl implements FriendLinkService {

    @Autowired
    private FriendLinkMapper friendLinkMapper;

    @Autowired
    private MailUtil mailUtil;

    /**
     * 获取友链列表。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findFriendLinkList() {

        LambdaQueryWrapper<FriendLinkDO> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(FriendLinkDO::getStatus, LinkStatusEnum.AUDIT_PASS.getStatus())
                .eq(FriendLinkDO::getIsDeleted, false)
                .notIn(FriendLinkDO::getId, 1L)
                .orderByAsc(FriendLinkDO::getCreateTime);
        List<FriendLinkDO> friendLinkDOList = friendLinkMapper.selectList(wrapper);

        //查询自己的友链
        FriendLinkDO friendLinkDO = friendLinkMapper.selectById(1L);

        FindFriendLinkListRspVO vos = new FindFriendLinkListRspVO();
        BeanUtils.copyProperties(friendLinkDO, vos);

        if (!CollectionUtils.isEmpty(friendLinkDOList)) {
            List<FindFriendLinkListRspVO> list = new ArrayList<>();
            for (FriendLinkDO linkDO : friendLinkDOList) {
                FindFriendLinkListRspVO vo = FindFriendLinkListRspVO.builder()
                        .id(linkDO.getId())
                        .name(linkDO.getName())
                        .url(linkDO.getUrl())
                        .logo(linkDO.getLogo())
                        .description(linkDO.getDescription())
                        .email(linkDO.getEmail())
                        .reason(linkDO.getReason())
                        .build();
                list.add(vo);

            }
            vos.setFriendLinkList(list);
        }

        return Result.success(vos);
    }

    /**
     * 添加友链。
     *
     * @param addFriendLinkReqVO 添加分类VO
     * @return 响应参数工具类
     */
    @Override
    public Result addLink(AddFriendLinkReqVO addFriendLinkReqVO) {
        String name = addFriendLinkReqVO.getName();
        String url = addFriendLinkReqVO.getUrl();

        LambdaQueryWrapper<FriendLinkDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FriendLinkDO::getName, name).or().eq(FriendLinkDO::getUrl, url);
        Long sum = friendLinkMapper.selectCount(wrapper);

        if (sum > 0) {
            return Result.error(ResultCodeEnum.LINK_IS_EXIST);
        }
        FriendLinkDO friendLinkDO = FriendLinkDO.builder()
                .name(name)
                .url(url)
                .logo(addFriendLinkReqVO.getLogo())
                .description(addFriendLinkReqVO.getDescription())
                .email(addFriendLinkReqVO.getEmail())
                .status(LinkStatusEnum.WAIT_AUDIT.getStatus())
                .isDeleted(false)
                .createTime(LocalDateTime.now())
                .build();

        friendLinkMapper.insert(friendLinkDO);
        sendMail();
        return Result.success();
    }

    /**
     * 异步发送邮件。
     */
    @Async("asyncServiceExecutor")
    public void sendMail() {
        try {
            mailUtil.sendHtml("flyfly725725@gmail.com", "你有一条友链申请待处理", "<p>有新的友链申请待处理，请登录后台处理</p>");
            log.info("友链申请通知邮件发送成功");
        } catch (Exception e) {
            log.error("友链申请通知邮件发送失败", e);
        }
    }
}
