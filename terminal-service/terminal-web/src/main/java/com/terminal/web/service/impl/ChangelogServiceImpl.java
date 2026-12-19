package com.terminal.web.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ChangelogDO;
import com.terminal.common.domain.mapper.ChangelogMapper;
import com.terminal.common.utils.ChangelogScopeUtil;
import com.terminal.common.utils.PageResult;
import com.terminal.web.model.vo.changelog.FindChangelogPageListReqVO;
import com.terminal.web.model.vo.changelog.FindChangelogPageListRspVO;
import com.terminal.web.service.ChangelogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 组装站点前台可见的更新日志分页。
 */
@Service
@RequiredArgsConstructor
public class ChangelogServiceImpl implements ChangelogService {

    private final ChangelogMapper changelogMapper;

    /**
     * 读取已发布版本，供站点更新日志按发布日期倒序分页展示。
     *
     * @param request 前台更新日志分页查询
     * @return 公开更新日志及分页信息
     */
    @Override
    public PageResult<FindChangelogPageListRspVO> findChangelogPageList(FindChangelogPageListReqVO request) {
        Page<ChangelogDO> page = changelogMapper.selectPublicPageList(request.getCurrent(), request.getSize());
        List<FindChangelogPageListRspVO> vos = page.getRecords().stream()
                .map(this::toListItem).collect(Collectors.toList());
        return PageResult.success(page, vos);
    }

    /**
     * 将持久化的更新日志和影响范围转换成站点日志可直接渲染的字段。
     *
     * @param changelog 更新日志记录
     * @return 前台已发布的更新日志
     */
    private FindChangelogPageListRspVO toListItem(ChangelogDO changelog) {
        return FindChangelogPageListRspVO.builder()
                .id(changelog.getId())
                .version(changelog.getVersion())
                .title(changelog.getTitle())
                .content(changelog.getContent())
                .scopes(ChangelogScopeUtil.split(changelog.getScope()))
                .isMilestone(changelog.getIsMilestone())
                .releaseDate(changelog.getReleaseDate())
                .createTime(changelog.getCreateTime())
                .build();
    }
}
