package com.terminal.web.service;

import com.terminal.common.utils.PageResult;
import com.terminal.web.model.vo.changelog.FindChangelogPageListReqVO;
import com.terminal.web.model.vo.changelog.FindChangelogPageListRspVO;

/**
 * 前台公开更新日志查询。
 */
public interface ChangelogService {

    /**
     * 读取已发布版本，供站点更新日志按类型分页展示。
     *
     * @param request 前台更新日志分页查询
     * @return 公开更新日志及分页信息
     */
    PageResult<FindChangelogPageListRspVO> findChangelogPageList(FindChangelogPageListReqVO request);
}
