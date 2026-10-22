package com.terminal.mp.service;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.tag.MpTagArticleListReqVO;

/**
 * 小程序标签 Service 接口
 */
public interface MpTagService {

    /**
     * 获取标签列表。
     *
     * @return 标签列表
     */
    Result findTagList();

    /**
     * 获取标签下文章列表。
     *
     * @param reqVO 小程序标签文章列表请求 VO
     * @return 文章列表
     */
    Result findTagArticlePageList(MpTagArticleListReqVO reqVO);
}
