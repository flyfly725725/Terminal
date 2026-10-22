package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.archive.FindArchiveArticlePageListReqVO;

/**
 * ClassName: ArchiveService
 * Package: com.terminal.weblog.web.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-23 10:25
 * @Version 1.0
 */
public interface ArchiveService {

    /**
     * 获取文章归档分页数据。
     *
     * @param findArchiveArticlePageListReqVO 文章归档分页 VO
     * @return 响应参数工具类
     */
    Result findArchivePageList(FindArchiveArticlePageListReqVO findArchiveArticlePageListReqVO);
}
