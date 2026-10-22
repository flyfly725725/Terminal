package com.terminal.mp.service;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.archive.MpArchiveListReqVO;

/**
 * 小程序归档 Service 接口
 */
public interface MpArchiveService {

    /**
     * 获取归档分页列表。
     *
     * @param reqVO 小程序归档列表请求 VO
     * @return 归档列表
     */
    Result findArchivePageList(MpArchiveListReqVO reqVO);
}
