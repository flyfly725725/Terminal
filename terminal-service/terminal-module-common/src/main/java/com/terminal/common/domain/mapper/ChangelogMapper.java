package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ChangelogDO;
import com.terminal.common.enums.ConstantEnum;
import org.springframework.util.StringUtils;

/**
 * 查询和维护站点更新日志。
 */
public interface ChangelogMapper extends BaseMapper<ChangelogDO> {

    /**
     * 分页读取游客和登录用户可见的已发布版本，同日版本按 ID 倒序排列。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @return 已发布且未删除的更新日志分页
     */
    default Page<ChangelogDO> selectPublicPageList(Long current, Long size) {
        return selectPage(new Page<>(current, size), Wrappers.<ChangelogDO>lambdaQuery()
                .eq(ChangelogDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode())
                .eq(ChangelogDO::getStatus, 1)
                .orderByDesc(ChangelogDO::getReleaseDate, ChangelogDO::getId));
    }

    /**
     * 按版本号或标题和发布状态检索可管理的更新日志。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @param keyword 版本号或标题关键词
     * @param status 发布状态
     * @return 符合筛选条件且未删除的更新日志分页
     */
    default Page<ChangelogDO> selectAdminPageList(Long current, Long size, String keyword, Integer status) {
        return selectPage(new Page<>(current, size), Wrappers.<ChangelogDO>lambdaQuery()
                .eq(ChangelogDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode())
                .and(StringUtils.hasText(keyword), query -> query.like(ChangelogDO::getVersion, keyword)
                        .or().like(ChangelogDO::getTitle, keyword))
                .eq(status != null, ChangelogDO::getStatus, status)
                .orderByDesc(ChangelogDO::getReleaseDate, ChangelogDO::getId));
    }

    /**
     * 读取仍可管理的更新日志记录。
     *
     * @param id 更新日志 ID
     * @return 未删除的记录，记录不存在或已删除时返回 null
     */
    default ChangelogDO selectNotDeletedById(Long id) {
        return selectOne(Wrappers.<ChangelogDO>lambdaQuery()
                .eq(ChangelogDO::getId, id)
                .eq(ChangelogDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode()));
    }

    /**
     * 在同一条 SQL 中判断删除状态并更新，防止并发编辑或发布覆盖删除结果。
     *
     * @param changelog 更新日志记录，包含待写入的非空字段
     * @return 受影响的记录数量
     */
    default int updateNotDeletedById(ChangelogDO changelog) {
        return update(changelog, Wrappers.<ChangelogDO>lambdaUpdate()
                .eq(ChangelogDO::getId, changelog.getId())
                .eq(ChangelogDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode()));
    }
}
