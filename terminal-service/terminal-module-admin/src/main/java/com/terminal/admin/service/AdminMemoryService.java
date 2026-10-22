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

    /**
     * 删除。
     *
     * @param deleteMemoryReqVO 删除VO
     * @return 响应参数工具类
     */
    Result deleteMemory(DeleteMemoryReqVO deleteMemoryReqVO);

    /**
     * 新增。
     *
     * @param addMemoryReqVO 添加碎记入参
     * @return 响应参数工具类
     */
    Result addMemory(AddMemoryReqVO addMemoryReqVO);

    /**
     * 更新。
     *
     * @param updateMemoryReqVO 更新VO
     * @return 响应参数工具类
     */
    Result updateMemory(UpdateMemoryReqVO updateMemoryReqVO);

    /**
     * 分页查询。
     *
     * @param findMemoryPageListVO 分页查询
     * @return 响应参数工具类
     */
    Result findMemoryPageList(FindMemoryPageListVO findMemoryPageListVO);

    /**
     * 查询详情。
     *
     * @param findMemoryDetailReqVO 查询碎记详情 VO
     * @return 响应参数工具类
     */
    Result findMemoryDetail(FindMemoryDetailReqVO findMemoryDetailReqVO);

    /**
     * 创作者碎记列表（只查自己的）。
     *
     * @param findMemoryPageListVO 分页查询
     * @return 响应参数工具类
     */
    Result findMyMemoryPageList(FindMemoryPageListVO findMemoryPageListVO);
}
