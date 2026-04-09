package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.FriendLinkDO;

/**
 * @Author: Smile
 * @Create: 26-4-8 15:42
 */
public interface FriendLinkMapper extends BaseMapper<FriendLinkDO> {


    default Page<FriendLinkDO> selectPageList(Long size, Long current, String name, String url, Integer status) {

        Page<FriendLinkDO> page = new Page<>(current, size);

        LambdaQueryWrapper<FriendLinkDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(name), FriendLinkDO::getName, name)
                .like(StringUtils.isNotBlank(url), FriendLinkDO::getUrl, url)
                .eq(ObjectUtils.isNotNull(status), FriendLinkDO::getStatus, status)
                .eq(FriendLinkDO::getIsDeleted, false)
                .orderByAsc(FriendLinkDO::getStatus,FriendLinkDO::getId)
                .orderByDesc(FriendLinkDO::getCreateTime);

        return selectPage(page, wrapper);
    }

}
