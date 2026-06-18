package com.terminal.web.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.MemoryDO;
import com.terminal.common.domain.mapper.MemoryMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.memory.FindMemoryDetailReqVO;
import com.terminal.web.model.vo.memory.FindMemoryDetailRspVO;
import com.terminal.web.model.vo.memory.FindMemoryPageListReqVO;
import com.terminal.web.model.vo.memory.FindMemoryPageListRspVO;
import com.terminal.web.service.MemoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author smile
 * @create 26-6-18 00:00
 */
@Service
@Slf4j
public class MemoryServiceImpl implements MemoryService {

    @Autowired
    private MemoryMapper memoryMapper;

    @Override
    public Result findMemoryPageList(FindMemoryPageListReqVO findMemoryPageListReqVO) {
        Long current = findMemoryPageListReqVO.getCurrent();
        Long size = findMemoryPageListReqVO.getSize();
        Integer type = findMemoryPageListReqVO.getType();

        Page<MemoryDO> memoryDOPage = memoryMapper.selectPageList(current, size, null, type);

        List<FindMemoryPageListRspVO> vos = new ArrayList<>();
        memoryDOPage.getRecords().forEach(memoryDO -> {
            FindMemoryPageListRspVO vo = FindMemoryPageListRspVO.builder()
                    .id(memoryDO.getId())
                    .title(memoryDO.getTitle())
                    .content(memoryDO.getContent())
                    .type(memoryDO.getType())
                    .recordTime(memoryDO.getRecordTime())
                    .build();
            vos.add(vo);
        });

        return PageResult.success(memoryDOPage, vos);
    }

    @Override
    public Result findMemoryDetail(FindMemoryDetailReqVO findMemoryDetailReqVO) {
        String id = findMemoryDetailReqVO.getId();

        MemoryDO memoryDO = memoryMapper.selectNotDeletedById(id);
        if (Objects.isNull(memoryDO)) {
            log.warn("id:{}，碎记不存在！", id);
            throw new BizException(ResultCodeEnum.MEMORY_NOT_EXIST);
        }

        FindMemoryDetailRspVO vo = FindMemoryDetailRspVO.builder()
                .id(memoryDO.getId())
                .title(memoryDO.getTitle())
                .content(memoryDO.getContent())
                .type(memoryDO.getType())
                .recordTime(memoryDO.getRecordTime())
                .createTime(memoryDO.getCreateTime())
                .build();

        return Result.success(vo);
    }
}
