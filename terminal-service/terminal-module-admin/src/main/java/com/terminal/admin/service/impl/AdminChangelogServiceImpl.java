package com.terminal.admin.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.admin.model.vo.changelog.AddChangelogReqVO;
import com.terminal.admin.model.vo.changelog.DeleteChangelogReqVO;
import com.terminal.admin.model.vo.changelog.FindAdminChangelogPageListReqVO;
import com.terminal.admin.model.vo.changelog.FindAdminChangelogPageListRspVO;
import com.terminal.admin.model.vo.changelog.UpdateChangelogReqVO;
import com.terminal.admin.model.vo.changelog.UpdateChangelogStatusReqVO;
import com.terminal.admin.service.AdminChangelogService;
import com.terminal.common.domain.entity.ChangelogDO;
import com.terminal.common.domain.mapper.ChangelogMapper;
import com.terminal.common.enums.ConstantEnum;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.ChangelogScopeUtil;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 维护站点更新日志的内容、可见状态和修改记录。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminChangelogServiceImpl implements AdminChangelogService {

    private static final int MAX_CONTENT_BYTES = 65_535;

    private final ChangelogMapper changelogMapper;

    /**
     * 分页检索管理员可维护的草稿和已发布版本。
     *
     * @param request 后台更新日志分页查询
     * @return 匹配筛选条件的更新日志及分页信息
     */
    @Override
    public PageResult<FindAdminChangelogPageListRspVO> findChangelogPageList(FindAdminChangelogPageListReqVO request) {
        Integer status = request.getStatus();
        if (status != null) {
            validateStatus(status);
        }
        String keyword = request.getKeyword() == null ? null : request.getKeyword().strip();
        Page<ChangelogDO> page = changelogMapper.selectAdminPageList(
                request.getCurrent(), request.getSize(), keyword, status);
        List<FindAdminChangelogPageListRspVO> vos = page.getRecords().stream()
                .map(this::toListItem).collect(Collectors.toList());
        return PageResult.success(page, vos);
    }

    /**
     * 创建更新日志并记录当前管理员的身份。
     *
     * @param request 新增更新日志请求
     * @return 新增成功响应
     */
    @Override
    public Result<Void> addChangelog(AddChangelogReqVO request) {
        ChangelogDO changelog = toWritableRecord(request);
        changelog.setCreateBy(StpUtil.getLoginIdAsString());
        changelog.setUpdateBy(changelog.getCreateBy());
        changelog.setIsDeleted(ConstantEnum.DATABASE_NOT_DELETE.getCode());
        changelogMapper.insert(changelog);
        return Result.success();
    }

    /**
     * 保存未删除日志的编辑内容及最后修改人。
     *
     * @param request 编辑更新日志请求
     * @return 更新成功响应
     */
    @Override
    public Result<Void> updateChangelog(UpdateChangelogReqVO request) {
        ChangelogDO changelog = toWritableRecord(request);
        changelog.setId(request.getId());
        return saveExisting(changelog);
    }

    /**
     * 将指定日志标记为删除，使其退出前后台列表。
     *
     * @param request 删除更新日志请求
     * @return 删除成功响应
     */
    @Override
    public Result<Void> deleteChangelog(DeleteChangelogReqVO request) {
        ChangelogDO changelog = ChangelogDO.builder()
                .id(request.getId())
                .isDeleted(ConstantEnum.DATABASE_IS_DELETE.getCode())
                .build();
        return saveExisting(changelog);
    }

    /**
     * 单独切换日志的发布状态并保留正文和其他字段。
     *
     * @param request 更新日志发布状态变更请求
     * @return 发布状态更新成功响应
     */
    @Override
    public Result<Void> updateChangelogStatus(UpdateChangelogStatusReqVO request) {
        validateStatus(request.getStatus());
        ChangelogDO changelog = ChangelogDO.builder()
                .id(request.getId())
                .status(request.getStatus())
                .build();
        return saveExisting(changelog);
    }

    /**
     * 校验日志内容可持久化并规范化影响范围，供新增与编辑复用。
     *
     * @param request 新增或编辑更新日志请求
     * @return 仅包含待写入内容字段的更新日志记录
     */
    private ChangelogDO toWritableRecord(AddChangelogReqVO request) {
        validateStatus(request.getStatus());
        if (request.getContent().getBytes(StandardCharsets.UTF_8).length > MAX_CONTENT_BYTES) {
            throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        }
        return ChangelogDO.builder()
                .version(request.getVersion().strip())
                .title(request.getTitle().strip())
                .content(request.getContent())
                .scope(String.join(",", ChangelogScopeUtil.split(request.getScope())))
                .isMilestone(request.getIsMilestone())
                .status(request.getStatus())
                .releaseDate(request.getReleaseDate())
                .build();
    }

    /**
     * 按未删除条件写入并留下管理员审计信息，兼容重复提交相同值。
     *
     * @param changelog 包含 ID 和待更新字段的更新日志记录
     * @return 更新成功响应
     */
    private Result<Void> saveExisting(ChangelogDO changelog) {
        changelog.setUpdateBy(StpUtil.getLoginIdAsString());
        changelog.setUpdateTime(LocalDateTime.now());
        int updated = changelogMapper.updateNotDeletedById(changelog);
        if (updated == 0 && changelogMapper.selectNotDeletedById(changelog.getId()) == null) {
            log.warn("更新日志不存在或已删除，id={}", changelog.getId());
            throw new BizException(ResultCodeEnum.CHANGELOG_NOT_FOUND);
        }
        return Result.success();
    }

    /**
     * 确保列表筛选和写入只使用已定义的草稿与已发布状态。
     *
     * @param status 更新日志发布状态，0 为草稿，1 为已发布
     */
    private void validateStatus(Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        }
    }

    /**
     * 将日志内容及影响范围组装为可展示和编辑的后台记录。
     *
     * @param changelog 更新日志记录
     * @return 后台更新日志列表记录
     */
    private FindAdminChangelogPageListRspVO toListItem(ChangelogDO changelog) {
        return FindAdminChangelogPageListRspVO.builder()
                .id(changelog.getId())
                .version(changelog.getVersion())
                .title(changelog.getTitle())
                .content(changelog.getContent())
                .scopes(ChangelogScopeUtil.split(changelog.getScope()))
                .isMilestone(changelog.getIsMilestone())
                .releaseDate(changelog.getReleaseDate())
                .createTime(changelog.getCreateTime())
                .status(changelog.getStatus())
                .updateTime(changelog.getUpdateTime())
                .build();
    }
}
