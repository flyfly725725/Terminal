package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.admin.model.vo.memory.*;
import com.terminal.admin.service.AdminMemoryService;
import com.terminal.common.domain.entity.MemoryDO;
import com.terminal.common.domain.mapper.MemoryMapper;
import com.terminal.common.enums.ConstantEnum;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.admin.utils.PermissionUtil;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * @author smile
 * @create 26-5-26 11:17
 */
@Service
@Slf4j
public class AdminMemoryServiceImpl implements AdminMemoryService {

    @Autowired
    private MemoryMapper memoryMapper;

    @Autowired
    private PermissionUtil permissionUtil;

    /**
     * 删除。
     *
     * @param deleteMemoryReqVO 删除VO
     * @return 响应参数工具类
     */
    @Override
    public Result deleteMemory(DeleteMemoryReqVO deleteMemoryReqVO) {

        String id = deleteMemoryReqVO.getId();

        MemoryDO memoryDO = memoryMapper.selectNotDeletedById(id);
        if (Objects.isNull(memoryDO)) {
            log.warn("id:{}，碎记不存在！", id);
            throw new BizException(ResultCodeEnum.MEMORY_NOT_EXIST);
        }

        // 校验数据归属
        permissionUtil.checkOwnership(memoryDO.getAuthorId());

        memoryDO.setIsDeleted(ConstantEnum.DATABASE_IS_DELETE.getCode());
        memoryDO.setUpdateTime(LocalDateTime.now());
        memoryMapper.updateById(memoryDO);
        return Result.success();
    }

    /**
     * 新增。
     *
     * @param addMemoryReqVO 添加碎记入参
     * @return 响应参数工具类
     */
    @Override
    public Result addMemory(AddMemoryReqVO addMemoryReqVO) {
        MemoryDO memoryDO = MemoryDO.builder()
                .id(UUID.randomUUID().toString())
                .title(addMemoryReqVO.getTitle())
                .content(addMemoryReqVO.getContent())
                .type(addMemoryReqVO.getType())
                .recordTime(addMemoryReqVO.getRecordTime())
                .authorId(permissionUtil.getCurrentUserId())
                .createBy(permissionUtil.getCurrentUserId())
                .isDeleted(ConstantEnum.DATABASE_NOT_DELETE.getCode())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        memoryMapper.insert(memoryDO);

        return Result.success();
    }

    /**
     * 更新。
     *
     * @param updateMemoryReqVO 更新VO
     * @return 响应参数工具类
     */
    @Override
    public Result updateMemory(UpdateMemoryReqVO updateMemoryReqVO) {
        String id = updateMemoryReqVO.getId();

        MemoryDO memory = memoryMapper.selectNotDeletedById(id);
        if (Objects.isNull(memory)) {
            log.warn("id:{}，碎记不存在！", id);
            throw new BizException(ResultCodeEnum.MEMORY_NOT_EXIST);
        }

        // 校验数据归属
        permissionUtil.checkOwnership(memory.getAuthorId());

        BeanUtils.copyProperties(updateMemoryReqVO, memory);
        memory.setUpdateTime(LocalDateTime.now());
        memory.setUpdateBy(permissionUtil.getCurrentUserId());
        memoryMapper.updateById(memory);
        return Result.success();
    }

    /**
     * 分页查询。
     *
     * @param findMemoryPageListVO 分页查询
     * @return 响应参数工具类
     */
    @Override
    public Result findMemoryPageList(FindMemoryPageListVO findMemoryPageListVO) {
        //分页参数
        Long current = findMemoryPageListVO.getCurrent();
        Long size = findMemoryPageListVO.getSize();
        String title = findMemoryPageListVO.getTitle();
        Integer type = findMemoryPageListVO.getType();

        Page<MemoryDO> memoryDOPage = memoryMapper.selectPageList(current, size, title, type);

        //封装VO
        List<FindMemoryPageListRspVO> vos = new ArrayList<>();
        memoryDOPage.getRecords().forEach(memoryDO -> {
            FindMemoryPageListRspVO vo = FindMemoryPageListRspVO.builder()
                    .id(memoryDO.getId())
                    .title(memoryDO.getTitle())
                    .content(memoryDO.getContent())
                    .type(memoryDO.getType())
                    .recordTime(memoryDO.getRecordTime())
                    .createTime(memoryDO.getCreateTime())
                    .build();
            vos.add(vo);
        });

        return PageResult.success(memoryDOPage, vos);
    }

    /**
     * 查询详情。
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
                .updateTime(memoryDO.getUpdateTime())
                .build();

        return Result.success(vo);
    }

    /**
     * 创作者碎记列表（只查自己的）。
     *
     * @param findMemoryPageListVO 分页查询
     * @return 响应参数工具类
     */
    @Override
    public Result findMyMemoryPageList(FindMemoryPageListVO findMemoryPageListVO) {
        //分页参数
        Long current = findMemoryPageListVO.getCurrent();
        Long size = findMemoryPageListVO.getSize();
        String title = findMemoryPageListVO.getTitle();
        Integer type = findMemoryPageListVO.getType();

        // 只查自己的
        Page<MemoryDO> memoryDOPage = memoryMapper.selectPageList(current, size, title, type, permissionUtil.getCurrentUserId());

        //封装VO
        List<FindMemoryPageListRspVO> vos = new ArrayList<>();
        memoryDOPage.getRecords().forEach(memoryDO -> {
            FindMemoryPageListRspVO vo = FindMemoryPageListRspVO.builder()
                    .id(memoryDO.getId())
                    .title(memoryDO.getTitle())
                    .content(memoryDO.getContent())
                    .type(memoryDO.getType())
                    .recordTime(memoryDO.getRecordTime())
                    .createTime(memoryDO.getCreateTime())
                    .build();
            vos.add(vo);
        });

        return PageResult.success(memoryDOPage, vos);
    }
}
