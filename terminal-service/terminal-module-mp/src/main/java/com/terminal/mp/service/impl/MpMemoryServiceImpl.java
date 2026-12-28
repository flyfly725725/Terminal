package com.terminal.mp.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.constant.Constants;
import com.terminal.common.domain.entity.MemoryDO;
import com.terminal.common.domain.mapper.MemoryMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.memory.MpMemoryDetailReqVO;
import com.terminal.mp.model.vo.memory.MpMemoryListReqVO;
import com.terminal.mp.service.MpMemoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 小程序碎记 Service 实现类
 */
@Slf4j
@Service
public class MpMemoryServiceImpl implements MpMemoryService {

    @Resource
    private MemoryMapper memoryMapper;

    /**
     * 获取碎记分页列表。
     *
     * @param reqVO 小程序碎记列表请求 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findMemoryPageList(MpMemoryListReqVO reqVO) {
        Page<MemoryDO> page = memoryMapper.selectPageList(
                reqVO.getCurrent(), reqVO.getSize(), null, reqVO.getType()
        );

        // 按月份分组
        List<Map<String, Object>> vos = page.getRecords().stream()
                .sorted(Comparator.comparing(MemoryDO::getRecordTime).reversed())
                .collect(Collectors.groupingBy(
                        memory -> memory.getRecordTime().format(Constants.YEAR_MONTH_FORMATTER),
                        LinkedHashMap::new,
                        Collectors.mapping(memory -> {
                            Map<String, Object> item = new HashMap<>();
                            item.put("id", memory.getId());
                            item.put("title", memory.getTitle());
                            item.put("content", memory.getContent());
                            item.put("type", memory.getType());
                            item.put("recordTime", memory.getRecordTime());
                            return item;
                        }, Collectors.toList())
                ))
                .entrySet().stream()
                .map(entry -> {
                    Map<String, Object> group = new HashMap<>();
                    group.put("recordTime", entry.getKey());
                    group.put("list", entry.getValue());
                    return group;
                })
                .collect(Collectors.toList());

        return PageResult.success(page, vos);
    }

    /**
     * 获取碎记详情。
     *
     * @param reqVO 小程序碎记详情请求 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findMemoryDetail(MpMemoryDetailReqVO reqVO) {
        String id = reqVO.getId();

        MemoryDO memory = memoryMapper.selectNotDeletedById(id);
        if (memory == null) {
            throw new BizException(ResultCodeEnum.MEMORY_NOT_EXIST);
        }

        Map<String, Object> vo = new HashMap<>();
        vo.put("id", memory.getId());
        vo.put("title", memory.getTitle());
        vo.put("content", memory.getContent());
        vo.put("type", memory.getType());
        vo.put("recordTime", memory.getRecordTime());
        vo.put("createTime", memory.getCreateTime());

        return Result.success(vo);
    }
}
