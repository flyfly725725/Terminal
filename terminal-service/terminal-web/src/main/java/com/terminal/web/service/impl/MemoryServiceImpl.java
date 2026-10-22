package com.terminal.web.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.constant.Constants;
import com.terminal.common.domain.entity.MemoryDO;
import com.terminal.common.domain.mapper.MemoryMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.memory.*;
import com.terminal.web.service.MemoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author smile
 * @create 26-6-18 00:00
 */
@Service
@Slf4j
public class MemoryServiceImpl implements MemoryService {

    @Autowired
    private MemoryMapper memoryMapper;

    /**
     * 获取碎记分页列表。
     *
     * @param findMemoryPageListReqVO 查询碎记分页 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findMemoryPageList(FindMemoryPageListReqVO findMemoryPageListReqVO) {
        Long current = findMemoryPageListReqVO.getCurrent();
        Long size = findMemoryPageListReqVO.getSize();
        Integer type = findMemoryPageListReqVO.getType();

        Page<MemoryDO> memoryDOPage = memoryMapper.selectPageList(current, size, null, type);

        //按月份分组，封装
        List<FindMemoryPageListRspVO> vos = memoryDOPage.getRecords().stream()
                .sorted(Comparator.comparing(MemoryDO::getRecordTime).reversed())
                .collect(Collectors.groupingBy(
                        memoryDO -> memoryDO.getRecordTime().format(Constants.YEAR_MONTH_FORMATTER),
                        LinkedHashMap::new,
                        Collectors.mapping(memoryDO -> FindMemoryRspVO.builder()
                                        .id(memoryDO.getId())
                                        .title(memoryDO.getTitle())
                                        .content(memoryDO.getContent())
                                        .type(memoryDO.getType())
                                        .recordTime(memoryDO.getRecordTime())
                                        .build(),
                                Collectors.toList())
                ))
                .entrySet().stream()
                .map(entry -> FindMemoryPageListRspVO.builder()
                        .recordTime(entry.getKey())
                        .list(entry.getValue())
                        .build())
                .collect(Collectors.toList());

        return PageResult.success(memoryDOPage, vos);
    }

    /**
     * 获取碎记详情。
     *
     * @param findMemoryDetailReqVO 查询碎记详情 VO
     * @return 响应参数工具类
     */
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
