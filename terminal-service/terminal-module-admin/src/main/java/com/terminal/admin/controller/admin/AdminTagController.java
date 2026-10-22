package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.tag.AddTagReqVO;
import com.terminal.admin.model.vo.tag.DeleteTagReqVO;
import com.terminal.admin.model.vo.tag.FindTagPageListReqVO;
import com.terminal.admin.model.vo.tag.SearchTagReqVO;
import com.terminal.admin.service.AdminTagService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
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
 * ClassName: AdmintagController
 * Package: com.terminal.weblog.admin.controller
 * Description:标签模块
 *
 * @Author: Fly
 * @Create: 25-7-20 0:06
 * @Version 1.0
 */

@RestController
@RequestMapping("/admin")
@Api(tags = "Admin 标签模块")
@SaCheckRole("ADMIN")
public class AdminTagController {

    @Resource
    private AdminTagService adminTagService;

    /**
     * 添加标签。
     *
     * @param addTagReqVO 添加标签VO
     * @return 响应参数工具类
     */
    @PostMapping("/tag/add")
    @ApiOperation(value = "添加标签")
    @ApiOperationLog(description = "添加标签")
    public Result addtag(@RequestBody AddTagReqVO addTagReqVO) {
        return adminTagService.addTag(addTagReqVO);
    }

    /**
     * 标签分页数据获取。
     *
     * @param findTagPageListReqVO 查询标签分页数据入参 VO
     * @return 分页查询响应参数工具类
     */
    @PostMapping("/tag/list")
    @ApiOperation(value = "标签分页数据获取")
    @ApiOperationLog(description = "标签分页数据获取")
    public PageResult findtagList(@RequestBody @Validated FindTagPageListReqVO findTagPageListReqVO) {
        return adminTagService.findTagList(findTagPageListReqVO);
    }

    /**
     * 删除标签。
     *
     * @param deletetagReqVO 删除标签入参VO
     * @return 响应参数工具类
     */
    @PostMapping("/tag/delete")
    @ApiOperation(value = "删除标签")
    @ApiOperationLog(description = "删除标签")
    public Result deletetag(@RequestBody @Validated DeleteTagReqVO deletetagReqVO) {
        return adminTagService.deleteTag(deletetagReqVO);
    }

    /**
     * 模糊查询标签列表。
     *
     * @param searchTagReqVO 模糊查询标签下拉列表数据获取入参VO
     * @return 响应参数工具类
     */
    @PostMapping("/tag/search")
    @ApiOperation(value = "模糊查询标签下拉列表数据获取")
    @ApiOperationLog(description = "模糊查询标签下拉列表数据获取")
    public Result searchTag(@RequestBody SearchTagReqVO searchTagReqVO) {
        return adminTagService.SearchTag(searchTagReqVO);
    }

    /**
     * 模糊查询标签列表。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/tag/select/list")
    @ApiOperation(value = "模糊查询标签下拉列表数据获取")
    @ApiOperationLog(description = "模糊查询标签下拉列表数据获取")
    public Result selectList() {
        return adminTagService.findTagSelectList();
    }
}
