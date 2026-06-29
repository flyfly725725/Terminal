package com.terminal.mp.service;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.memory.MpMemoryDetailReqVO;
import com.terminal.mp.model.vo.memory.MpMemoryListReqVO;

/**
 * 小程序碎记 Service 接口
 */
public interface MpMemoryService {

    /**
     * 获取碎记分页列表
     *
     * @param reqVO 查询参数
     * @return 碎记列表
     */
    Result findMemoryPageList(MpMemoryListReqVO reqVO);

    /**
     * 获取碎记详情
     *
     * @param reqVO 查询参数
     * @return 碎记详情
     */
    Result findMemoryDetail(MpMemoryDetailReqVO reqVO);
}
