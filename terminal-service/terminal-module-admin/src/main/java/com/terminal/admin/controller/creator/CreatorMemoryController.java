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
@SaCheckRole("CREATOR")
public class CreatorMemoryController {

    @Resource
    private AdminMemoryService adminMemoryService;

    /**
     * 我的碎记列表（只看自己的）。
     *
     * @param reqVO 分页查询
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @ApiOperation(value = "我的碎记列表")
    @ApiOperationLog(description = "我的碎记列表")
    public Result findMyMemoryPageList(@RequestBody @Validated FindMemoryPageListVO reqVO) {
        return adminMemoryService.findMyMemoryPageList(reqVO);
    }

    /**
     * 读取指定碎记的编辑详情。
     *
     * @param reqVO 查询碎记详情 VO
     * @return 响应参数工具类
     */
    @PostMapping("/detail")
    @ApiOperation(value = "查询详情")
    @ApiOperationLog(description = "查询详情")
    public Result findMemoryDetail(@RequestBody @Validated FindMemoryDetailReqVO reqVO) {
        return adminMemoryService.findMemoryDetail(reqVO);
    }

    /**
     * 保存新建碎记。
     *
     * @param reqVO 添加碎记入参
     * @return 响应参数工具类
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增碎记")
    @ApiOperationLog(description = "新增碎记")
    @SaCheckRole("CREATOR")
    public Result addMemory(@RequestBody @Validated AddMemoryReqVO reqVO) {
        return adminMemoryService.addMemory(reqVO);
    }

    /**
     * 保存碎记修改内容。
     *
     * @param reqVO 更新VO
     * @return 响应参数工具类
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新碎记")
    @ApiOperationLog(description = "更新碎记")
    @SaCheckRole("CREATOR")
    public Result updateMemory(@RequestBody @Validated UpdateMemoryReqVO reqVO) {
        return adminMemoryService.updateMemory(reqVO);
    }

    /**
     * 删除指定碎记。
     *
     * @param reqVO 删除VO
     * @return 响应参数工具类
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除碎记")
    @ApiOperationLog(description = "删除碎记")
    @SaCheckRole("CREATOR")
    public Result deleteMemory(@RequestBody @Validated DeleteMemoryReqVO reqVO) {
        return adminMemoryService.deleteMemory(reqVO);
    }
}
