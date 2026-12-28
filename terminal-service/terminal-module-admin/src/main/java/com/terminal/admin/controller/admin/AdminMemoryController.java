package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.memory.AddMemoryReqVO;
import com.terminal.admin.model.vo.memory.DeleteMemoryReqVO;
import com.terminal.admin.model.vo.memory.FindMemoryDetailReqVO;
import com.terminal.admin.model.vo.memory.FindMemoryPageListVO;
import com.terminal.admin.model.vo.memory.UpdateMemoryReqVO;
import com.terminal.admin.service.AdminMemoryService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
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
 * @create 26-5-26 11:08
 */

@Slf4j
@Tag(name = "人间碎记")
@RestController
@RequestMapping("/admin/memory")
@SaCheckRole("ADMIN")
public class AdminMemoryController {

    @Autowired
    private AdminMemoryService adminMemoryService;

    /**
     * 删除指定碎记。
     *
     * @param deleteMemoryReqVO 删除VO
     * @return 响应参数工具类
     */
    @PostMapping("/delete")
    @Operation(summary = "删除")
    @ApiOperationLog(description = "删除")
    public Result deleteMemory(@RequestBody @Validated DeleteMemoryReqVO deleteMemoryReqVO) {
        return adminMemoryService.deleteMemory(deleteMemoryReqVO);
    }

    /**
     * 保存新建碎记。
     *
     * @param addMemoryReqVO 添加碎记入参
     * @return 响应参数工具类
     */
    @PostMapping("/add")
    @Operation(summary = "新增")
    @ApiOperationLog(description = "新增")
    public Result addMemory(@RequestBody @Validated AddMemoryReqVO addMemoryReqVO) {
        return adminMemoryService.addMemory(addMemoryReqVO);
    }

    /**
     * 保存碎记修改内容。
     *
     * @param updateMemoryReqVO 更新VO
     * @return 响应参数工具类
     */
    @PostMapping("/update")
    @Operation(summary = "更新")
    @ApiOperationLog(description = "更新")
    public Result updateMemory(@RequestBody @Validated UpdateMemoryReqVO updateMemoryReqVO) {
        return adminMemoryService.updateMemory(updateMemoryReqVO);
    }

    /**
     * 分页查询碎记管理记录。
     *
     * @param findMemoryPageListVO 分页查询
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "分页查询")
    @ApiOperationLog(description = "分页查询")
    public Result findMemoryPageList(@RequestBody @Validated FindMemoryPageListVO findMemoryPageListVO) {
        return adminMemoryService.findMemoryPageList(findMemoryPageListVO);
    }

    /**
     * 读取指定碎记的编辑详情。
     *
     * @param findMemoryDetailReqVO 查询碎记详情 VO
     * @return 响应参数工具类
     */
    @PostMapping("/detail")
    @Operation(summary = "查询详情")
    @ApiOperationLog(description = "查询详情")
    public Result findMemoryDetail(@RequestBody @Validated FindMemoryDetailReqVO findMemoryDetailReqVO) {
        return adminMemoryService.findMemoryDetail(findMemoryDetailReqVO);
    }

}
