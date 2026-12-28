package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.enums.memory.MemoryTypeEnum;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.memory.FindMemoryDetailReqVO;
import com.terminal.web.model.vo.memory.FindMemoryPageListReqVO;
import com.terminal.web.service.MemoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author smile
 * @create 26-6-7 10:49
 * <p>
 * 人间碎记
 */

@Slf4j
@Tag(name = "人间碎记")
@RestController
@RequestMapping("/memory")
public class MemoryController {

    @Autowired
    private MemoryService memoryService;

    /**
     * 获取碎记分页列表。
     *
     * @param findMemoryPageListReqVO 查询碎记分页 VO
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "获取碎记分页列表")
    @ApiOperationLog(description = "获取碎记分页列表")
    @RateLimiter(key = "memory:list", time = 60, count = 60)
    public Result findMemoryPageList(@RequestBody @Validated FindMemoryPageListReqVO findMemoryPageListReqVO) {
        return memoryService.findMemoryPageList(findMemoryPageListReqVO);
    }

    /**
     * 获取碎记详情。
     *
     * @param findMemoryDetailReqVO 查询碎记详情 VO
     * @return 响应参数工具类
     */
    @PostMapping("/detail")
    @Operation(summary = "获取碎记详情")
    @ApiOperationLog(description = "获取碎记详情")
    @RateLimiter(key = "memory:detail", time = 60, count = 60)
    public Result findMemoryDetail(@RequestBody @Validated FindMemoryDetailReqVO findMemoryDetailReqVO) {
        return memoryService.findMemoryDetail(findMemoryDetailReqVO);
    }

    /**
     * 获取碎记类型。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/type")
    @Operation(summary = "获取碎记类型")
    @ApiOperationLog(description = "获取碎记类型")
    @RateLimiter(key = "memory:type", time = 60, count = 120)
    public Result findMemoryType() {
        return Result.success(MemoryTypeEnum.getAllMemoryType());
    }
}
