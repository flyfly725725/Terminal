package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.memory.FindMemoryDetailReqVO;
import com.terminal.web.model.vo.memory.FindMemoryPageListReqVO;

/**
 * @author smile
 * @create 26-6-18 00:00
 */
public interface MemoryService {

    /**
     * 获取碎记分页列表。
     *
     * @param findMemoryPageListReqVO 查询碎记分页 VO
     * @return 响应参数工具类
     */
    Result findMemoryPageList(FindMemoryPageListReqVO findMemoryPageListReqVO);

    /**
     * 获取碎记详情。
     *
     * @param findMemoryDetailReqVO 查询碎记详情 VO
     * @return 响应参数工具类
     */
    Result findMemoryDetail(FindMemoryDetailReqVO findMemoryDetailReqVO);
}
