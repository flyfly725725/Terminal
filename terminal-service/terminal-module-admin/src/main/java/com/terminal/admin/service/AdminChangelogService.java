package com.terminal.admin.service;

import com.terminal.admin.model.vo.changelog.AddChangelogReqVO;
import com.terminal.admin.model.vo.changelog.DeleteChangelogReqVO;
import com.terminal.admin.model.vo.changelog.FindAdminChangelogPageListReqVO;
import com.terminal.admin.model.vo.changelog.FindAdminChangelogPageListRspVO;
import com.terminal.admin.model.vo.changelog.UpdateChangelogReqVO;
import com.terminal.admin.model.vo.changelog.UpdateChangelogStatusReqVO;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;

/**
 * 管理员维护站点更新日志。
 */
public interface AdminChangelogService {

    /**
     * 分页检索管理员可维护的草稿和已发布版本。
     *
     * @param request 后台更新日志分页查询
     * @return 匹配筛选条件的更新日志及分页信息
     */
    PageResult<FindAdminChangelogPageListRspVO> findChangelogPageList(FindAdminChangelogPageListReqVO request);

    /**
     * 创建更新日志并记录当前管理员的身份。
     *
     * @param request 新增更新日志请求
     * @return 新增成功响应
     */
    Result<Void> addChangelog(AddChangelogReqVO request);

    /**
     * 保存未删除日志的编辑内容及最后修改人。
     *
     * @param request 编辑更新日志请求
     * @return 更新成功响应
     */
    Result<Void> updateChangelog(UpdateChangelogReqVO request);

    /**
     * 将指定日志标记为删除，使其退出前后台列表。
     *
     * @param request 删除更新日志请求
     * @return 删除成功响应
     */
    Result<Void> deleteChangelog(DeleteChangelogReqVO request);

    /**
     * 单独切换日志的发布状态并保留正文和其他字段。
     *
     * @param request 更新日志发布状态变更请求
     * @return 发布状态更新成功响应
     */
    Result<Void> updateChangelogStatus(UpdateChangelogStatusReqVO request);
}
