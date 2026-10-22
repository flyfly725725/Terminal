package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.tag.FindTagArticlePageListReqVO;

/**
 * ClassName: TagService
 * Package: com.terminal.weblog.web.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-21 20:28
 * @Version 1.0
 */
public interface TagService {

    /**
     * 获取标签列表。
     *
     * @return 响应参数工具类
     */
    Result findTagList();

    /**
     * 获取标签文章列表。
     *
     * @param findTagArticlePageListReqVO 标签文章分页请求
     * @return 响应参数工具类
     */
    Result findTagPageList(FindTagArticlePageListReqVO findTagArticlePageListReqVO);
}
