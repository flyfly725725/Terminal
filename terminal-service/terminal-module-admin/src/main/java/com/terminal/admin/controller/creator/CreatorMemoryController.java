package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.memory.AddMemoryReqVO;
import com.terminal.admin.model.vo.memory.DeleteMemoryReqVO;
import com.terminal.admin.model.vo.memory.FindMemoryDetailReqVO;
import com.terminal.admin.model.vo.memory.FindMemoryPageListVO;
import com.terminal.admin.model.vo.memory.UpdateMemoryReqVO;
import com.terminal.admin.service.AdminMemoryService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 创作者碎记模块
 */
@RestController
@RequestMapping("/creator/memory")
@Api(tags = "创作者碎记模块")
@SaCheckRole("originator")
public class CreatorMemoryController {

    @Resource
    private AdminMemoryService adminMemoryService;

    /**
     * 我的碎记列表（只看自己的）
     */
    @PostMapping("/list")
    @ApiOperation(value = "我的碎记列表")
    @ApiOperationLog(description = "我的碎记列表")
    public Result findMyMemoryPageList(@RequestBody @Validated FindMemoryPageListVO reqVO) {
        return adminMemoryService.findMyMemoryPageList(reqVO);
    }

    /**
     * 查询详情
     */
    @PostMapping("/detail")
    @ApiOperation(value = "查询详情")
    @ApiOperationLog(description = "查询详情")
    public Result findMemoryDetail(@RequestBody @Validated FindMemoryDetailReqVO reqVO) {
        return adminMemoryService.findMemoryDetail(reqVO);
    }

    /**
     * 新增碎记
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增碎记")
    @ApiOperationLog(description = "新增碎记")
    @SaCheckRole("originator")
    public Result addMemory(@RequestBody @Validated AddMemoryReqVO reqVO) {
        return adminMemoryService.addMemory(reqVO);
    }

    /**
     * 更新碎记
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新碎记")
    @ApiOperationLog(description = "更新碎记")
    @SaCheckRole("originator")
    public Result updateMemory(@RequestBody @Validated UpdateMemoryReqVO reqVO) {
        return adminMemoryService.updateMemory(reqVO);
    }

    /**
     * 删除碎记
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除碎记")
    @ApiOperationLog(description = "删除碎记")
    @SaCheckRole("originator")
    public Result deleteMemory(@RequestBody @Validated DeleteMemoryReqVO reqVO) {
        return adminMemoryService.deleteMemory(reqVO);
    }
}
