package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.category.AddCategoryReqVO;
import com.terminal.admin.service.AdminCategoryService;
import com.terminal.admin.model.vo.category.DeleteCategoryReqVO;
import com.terminal.admin.model.vo.category.FindCategoryPageListReqVO;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * ClassName: AdminCategoryController
 * Package: com.terminal.weblog.admin.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-7-20 0:06
 * @Version 1.0
 */

@RestController
@RequestMapping("/admin")
@Tag(name = "Admin 分类模块")
@SaCheckRole("ADMIN")
public class AdminCategoryController {

    @Resource
    private AdminCategoryService adminCategoryService;

    /**
     * 添加分类。
     *
     * @param addCategoryReqVO 添加分类VO
     * @return 响应参数工具类
     */
    @PostMapping("/category/add")
    @Operation(summary = "添加分类")
    @ApiOperationLog(description = "添加分类")
    public Result addCategory(@RequestBody AddCategoryReqVO addCategoryReqVO) {
        return adminCategoryService.addCategory(addCategoryReqVO);
    }

    /**
     * 分类分页数据获取。
     *
     * @param findCategoryPageListReqVO 分页查询入参OV
     * @return 分页查询响应参数工具类
     */
    @PostMapping("/category/list")
    @Operation(summary = "分类分页数据获取")
    @ApiOperationLog(description = "分类分页数据获取")
    public PageResult findCategoryList(@RequestBody @Validated FindCategoryPageListReqVO findCategoryPageListReqVO) {
        return adminCategoryService.findCategoryList(findCategoryPageListReqVO);
    }

    /**
     * 删除分类。
     *
     * @param deleteCategoryReqVO 删除分类入参VO
     * @return 响应参数工具类
     */
    @PostMapping("/category/delete")
    @Operation(summary = "删除分类")
    @ApiOperationLog(description = "删除分类")
    public Result deleteCategory(@RequestBody @Validated DeleteCategoryReqVO deleteCategoryReqVO) {
        return adminCategoryService.deleteCategory(deleteCategoryReqVO);
    }

    /**
     * 获取所有分类。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/category/select/list")
    @Operation(summary = "分类 Select 下拉列表数据获取")
    @ApiOperationLog(description = "分类 Select 下拉列表数据获取")
    public Result selectList() {
        return adminCategoryService.findCategorySelectList();
    }
}
