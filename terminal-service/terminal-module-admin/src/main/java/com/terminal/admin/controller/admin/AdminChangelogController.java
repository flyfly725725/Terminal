package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.changelog.AddChangelogReqVO;
import com.terminal.admin.model.vo.changelog.DeleteChangelogReqVO;
import com.terminal.admin.model.vo.changelog.FindAdminChangelogPageListReqVO;
import com.terminal.admin.model.vo.changelog.FindAdminChangelogPageListRspVO;
import com.terminal.admin.model.vo.changelog.UpdateChangelogReqVO;
import com.terminal.admin.model.vo.changelog.UpdateChangelogStatusReqVO;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.admin.service.AdminChangelogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 站点更新日志管理接口。
 */
@RestController
@RequestMapping("/admin/changelog")
@Tag(name = "后台更新日志")
@SaCheckRole("ADMIN")
@RequiredArgsConstructor
public class AdminChangelogController {

    private final AdminChangelogService changelogService;

    /**
     * 分页检索管理员可维护的草稿和已发布版本。
     *
     * @param request 后台更新日志分页查询
     * @return 匹配筛选条件的更新日志及分页信息
     */
    @PostMapping("/list")
    @Operation(summary = "查询后台更新日志")
    @ApiOperationLog(description = "查询后台更新日志", logResult = false)
    public PageResult<FindAdminChangelogPageListRspVO> findChangelogPageList(
            @RequestBody @Validated FindAdminChangelogPageListReqVO request) {
        return changelogService.findChangelogPageList(request);
    }

    /**
     * 创建更新日志并记录当前管理员的身份。
     *
     * @param request 新增更新日志请求
     * @return 新增成功响应
     */
    @PostMapping("/add")
    @Operation(summary = "新增更新日志")
    @ApiOperationLog(description = "新增更新日志")
    public Result<Void> addChangelog(@RequestBody @Validated AddChangelogReqVO request) {
        return changelogService.addChangelog(request);
    }

    /**
     * 保存未删除日志的编辑内容及最后修改人。
     *
     * @param request 编辑更新日志请求
     * @return 更新成功响应
     */
    @PostMapping("/update")
    @Operation(summary = "编辑更新日志")
    @ApiOperationLog(description = "编辑更新日志")
    public Result<Void> updateChangelog(@RequestBody @Validated UpdateChangelogReqVO request) {
        return changelogService.updateChangelog(request);
    }

    /**
     * 将指定日志标记为删除，使其退出前后台列表。
     *
     * @param request 删除更新日志请求
     * @return 删除成功响应
     */
    @PostMapping("/delete")
    @Operation(summary = "删除更新日志")
    @ApiOperationLog(description = "删除更新日志")
    public Result<Void> deleteChangelog(@RequestBody @Validated DeleteChangelogReqVO request) {
        return changelogService.deleteChangelog(request);
    }

    /**
     * 单独切换日志的发布状态并保留正文和其他字段。
     *
     * @param request 更新日志发布状态变更请求
     * @return 发布状态更新成功响应
     */
    @PostMapping("/status/update")
    @Operation(summary = "切换更新日志发布状态")
    @ApiOperationLog(description = "切换更新日志发布状态")
    public Result<Void> updateChangelogStatus(@RequestBody @Validated UpdateChangelogStatusReqVO request) {
        return changelogService.updateChangelogStatus(request);
    }
}
