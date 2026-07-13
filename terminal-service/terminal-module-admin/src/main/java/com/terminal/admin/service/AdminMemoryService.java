package com.terminal.admin.service;

import com.terminal.admin.model.vo.memory.AddMemoryReqVO;
import com.terminal.admin.model.vo.memory.DeleteMemoryReqVO;
import com.terminal.admin.model.vo.memory.FindMemoryDetailReqVO;
import com.terminal.admin.model.vo.memory.FindMemoryPageListVO;
import com.terminal.admin.model.vo.memory.UpdateMemoryReqVO;
import com.terminal.common.utils.Result;

/**
 * @author smile
 * @create 26-5-26 11:15
 */
public interface AdminMemoryService {

    Result deleteMemory(DeleteMemoryReqVO deleteMemoryReqVO);

    Result addMemory(AddMemoryReqVO addMemoryReqVO);

    Result updateMemory(UpdateMemoryReqVO updateMemoryReqVO);

    Result findMemoryPageList(FindMemoryPageListVO findMemoryPageListVO);

    Result findMemoryDetail(FindMemoryDetailReqVO findMemoryDetailReqVO);

    /**
     * 创作者碎记列表（只查自己的）
     */
    Result findMyMemoryPageList(FindMemoryPageListVO findMemoryPageListVO);
}
