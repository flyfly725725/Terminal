package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.search.SearchArticlePageListReqVO;

/**
 * ClassName: SearchService
 * Package: com.terminal.web.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-15 21:54
 * @Version 1.0
 */
public interface SearchService {


    /**
     * 关键词分页搜索文章。
     *
     * @param searchArticlePageListReqVO 文章搜索 VO
     * @return 响应参数工具类
     */
    Result searchArticlePageList(SearchArticlePageListReqVO searchArticlePageListReqVO);


}
