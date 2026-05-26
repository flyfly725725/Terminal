package com.terminal.admin.controller;

import com.terminal.admin.model.vo.memory.AddMemoryReqVO;
import com.terminal.admin.model.vo.memory.DeleteMemoryReqVO;
import com.terminal.admin.model.vo.memory.FindMemoryPageListVO;
import com.terminal.admin.model.vo.memory.UpdateMemoryReqVO;
import com.terminal.admin.service.AdminMemoryService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
@Api(tags = "人间碎记")
@RestController
@RequestMapping("/admin/memory")
public class AdminMemoryController {

    @Autowired
    private AdminMemoryService adminMemoryService;

    /**
     * 删除
     *
     * @param deleteMemoryReqVO 删除vo
     * @return R
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除")
    @ApiOperationLog(description = "删除")
    public Result deleteMemory(@RequestBody @Validated DeleteMemoryReqVO deleteMemoryReqVO) {
        return adminMemoryService.deleteMemory(deleteMemoryReqVO);
    }

    /**
     * 新增
     *
     * @param addMemoryReqVO 新增vo
     * @return R
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增")
    @ApiOperationLog(description = "新增")
    public Result addMemory(@RequestBody @Validated AddMemoryReqVO addMemoryReqVO) {
        return adminMemoryService.addMemory(addMemoryReqVO);
    }

    /**
     * 更新
     *
     * @param updateMemoryReqVO 更新vo
     * @return R
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新")
    @ApiOperationLog(description = "更新")
    public Result updateMemory(@RequestBody @Validated UpdateMemoryReqVO updateMemoryReqVO) {
        return adminMemoryService.updateMemory(updateMemoryReqVO);
    }

    /**
     * 分页查询
     * @param findMemoryPageListVO 查询vo
     * @return  R
     */
    @PostMapping("/list")
    public Result list(@RequestBody @Validated FindMemoryPageListVO findMemoryPageListVO){
        return adminMemoryService.list(findMemoryPageListVO);
        }

}
