package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.admin.model.vo.tag.*;
import com.terminal.admin.service.AdminTagService;
import com.terminal.common.domain.entity.ArticleTagRelDO;
import com.terminal.common.domain.entity.TagDO;
import com.terminal.common.domain.mapper.ArticleTagRelMapper;
import com.terminal.common.domain.mapper.TagMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.model.vo.SelectRspVO;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ClassName: AdminCategoryServiceImpl
 * Package: com.terminal.weblog.admin.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-7-19 23:48
 * @Version 1.0
 */
@Service
@Slf4j
public class AdminTagServiceImpl implements AdminTagService {

    @Resource
    private TagMapper tagMapper;

    @Resource
    private ArticleTagRelMapper articleTagRelMapper;

    /**
     * 新增标签
     *
     * @param addTagReqVO
     * @return R
     */
    @Override
    public Result addTag(AddTagReqVO addTagReqVO) {

        TagDO tagDO = tagMapper.selectByName(addTagReqVO.getName());

        if (Objects.nonNull(tagDO)) {
            log.warn("标签名称：{}，此标签已存在！", addTagReqVO.getName());
            return Result.error(ResultCodeEnum.TAG_NAME_IS_EXISTED);
        }

        TagDO build = TagDO.builder()
                .name(addTagReqVO.getName())
                .isDeleted(false)
                .build();

        tagMapper.insert(build);
        return Result.success();
    }

    @Override
    public PageResult findTagList(FindTagPageListReqVO findTagPageListReqVO) {
        Long current = findTagPageListReqVO.getCurrent();
        Long size = findTagPageListReqVO.getSize();

        Page<TagDO> page = new Page<>(current, size);

        LambdaQueryWrapper<TagDO> wrapper = new LambdaQueryWrapper<>();

        String name = findTagPageListReqVO.getName();
        LocalDate startDate = findTagPageListReqVO.getStartDate();
        LocalDate endDate = findTagPageListReqVO.getEndDate();

        wrapper.like(StringUtils.isNotBlank(name), TagDO::getName, name)
                .ge(Objects.nonNull(startDate), TagDO::getCreateTime, startDate)
                .le(Objects.nonNull(endDate), TagDO::getCreateTime, endDate)
                .eq(TagDO::getIsDeleted, false)
                .orderByDesc(TagDO::getCreateTime);

        Page<TagDO> tagDOPage = tagMapper.selectPage(page, wrapper);

        List<TagDO> records = tagDOPage.getRecords();

        List<FindTagPageListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(records)) {
            vos = records.stream()
                    .map(TagDO -> FindTagPageListRspVO.builder()
                            .id(TagDO.getId())
                            .name(TagDO.getName())
                            .createTime(TagDO.getCreateTime())
                            .build())
                    .collect(Collectors.toList());
        }

        return PageResult.success(tagDOPage, vos);
    }


    @Override
    public Result deleteTag(DeleteTagReqVO deleteCategoryReqVO) {

        Long id = deleteCategoryReqVO.getId();
        TagDO tagDO = tagMapper.selectById(id);

        if (Objects.isNull(tagDO)) {
            log.warn("标签id：{}，此标签不存在！", id);
            throw new BizException(ResultCodeEnum.TAG_NOT_EXIST);
        }

        // 校验该标签下是否有关联的文章，若有，则不允许删除，提示用户需要先删除标签下的文章
        ArticleTagRelDO articleTagRelDO = articleTagRelMapper.selectOneByTagId(id);
        if (Objects.nonNull(articleTagRelDO)) {
            log.warn("此标签下有文章，无法删除：标签ID：{}", id);
            throw new BizException(ResultCodeEnum.TAG_NOT_DELETE);
        }

        tagDO.setIsDeleted(true);
        tagDO.setUpdateTime(LocalDateTime.now());
        tagMapper.updateById(tagDO);
        return Result.success();
    }

    @Override
    public Result SearchTag(SearchTagReqVO searchTagReqVO) {
        String name = searchTagReqVO.getName();
        List<TagDO> tagDOS = tagMapper.selectByKey(name);

        List<SelectRspVO> vos = null;
        if (!CollectionUtils.isEmpty(tagDOS)) {
            vos = tagDOS.stream()
                    .map(TagDO -> SelectRspVO.builder()
                            .label(TagDO.getName())
                            .value(TagDO.getId())
                            .build())
                    .collect(Collectors.toList());
        }
        return Result.success(vos);
    }

    @Override
    public Result findTagSelectList() {
        LambdaQueryWrapper<TagDO> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(TagDO::getIsDeleted, false);
        List<TagDO> tagDOS = tagMapper.selectList(wrapper);

        List<SelectRspVO> vos = null;
        if (!CollectionUtils.isEmpty(tagDOS)) {
            vos = tagDOS.stream()
                    .map(TagDO -> SelectRspVO.builder()
                            .label(TagDO.getName())
                            .value(TagDO.getId())
                            .build())
                    .collect(Collectors.toList());
        }
        return Result.success(vos);
    }
}
