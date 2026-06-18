package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.memory.FindMemoryDetailReqVO;
import com.terminal.web.model.vo.memory.FindMemoryPageListReqVO;

/**
 * @author smile
 * @create 26-6-18 00:00
 */
public interface MemoryService {

    Result findMemoryPageList(FindMemoryPageListReqVO findMemoryPageListReqVO);

    Result findMemoryDetail(FindMemoryDetailReqVO findMemoryDetailReqVO);
}
