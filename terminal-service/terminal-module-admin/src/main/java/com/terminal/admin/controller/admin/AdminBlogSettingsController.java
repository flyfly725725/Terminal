package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.blogsetting.UpdateBlogSettingsReqVO;
import com.terminal.admin.service.AdminBlogSettingsService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: AdminBlogSettingsController
 * Package: com.terminal.weblog.admin.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-10 21:10
 * @Version 1.0
 */

@RestController
@RequestMapping("/admin/blog/settings")
@Tag(name = "Admin 博客设置模块")
@SaCheckRole("ADMIN")
public class AdminBlogSettingsController {

    @Autowired
    private AdminBlogSettingsService blogSettingsService;

    /**
     * 博客基础信息修改。
     *
     * @param updateBlogSettingsReqVO  博客基础信息修改 VO
     * @return 响应参数工具类
     */
    @PostMapping("/update")
    @Operation(summary = "博客基础信息修改")
    @ApiOperationLog(description = "博客基础信息修改")
    public Result updateBlogSettings(@RequestBody @Validated UpdateBlogSettingsReqVO updateBlogSettingsReqVO) {
        return blogSettingsService.updateBlogSettings(updateBlogSettingsReqVO);
    }

    /**
     * 获取博客设置详情。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/detail")
    @Operation(summary = "获取博客设置详情")
    @ApiOperationLog(description = "获取博客设置详情")
    public Result findDetail(){
        return blogSettingsService.findDetail();
    }

    /**
     * 获取可关联到关于我菜单的文章选项。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/about/article/select/list")
    @Operation(summary = "获取关于我关联文章选项")
    @ApiOperationLog(description = "获取关于我关联文章选项")
    public Result findAboutArticleSelectList() {
        return blogSettingsService.findAboutArticleSelectList();
    }
}
