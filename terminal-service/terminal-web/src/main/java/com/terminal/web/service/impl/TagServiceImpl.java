package com.terminal.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.ArticleTagRelDO;
import com.terminal.common.domain.entity.TagDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.ArticleTagRelMapper;
import com.terminal.common.domain.mapper.TagMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.tag.FindTagArticlePageListReqVO;
import com.terminal.web.model.vo.tag.FindTagArticlePageListRspVO;
import com.terminal.web.model.vo.tag.FindTagListRspVO;
import com.terminal.web.service.TagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ClassName: TagServiceImpl
 * Package: com.terminal.weblog.web.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-21 20:28
 * @Version 1.0
 */
@Service
@Slf4j
public class TagServiceImpl implements TagService {

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ArticleTagRelMapper articleTagRelMapper;

    /**
     * 获取标签列表。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findTagList() {
        LambdaQueryWrapper<TagDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TagDO::getIsDeleted, false)
                .orderByDesc(TagDO::getCreateTime);

        List<TagDO> tagList = tagMapper.selectList(wrapper);

        List<FindTagListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(tagList)) {
            vos = tagList.stream()
                    .map(tag -> FindTagListRspVO.builder()
                            .id(tag.getId())
                            .name(tag.getName())
                            .build())
                    .collect(Collectors.toList());
        }
        return Result.success(vos);
    }

    /**
     * 获取标签文章列表。
     *
     * @param findTagArticlePageListReqVO 标签文章分页请求
     * @return 响应参数工具类
     */
    @Override
    public Result findTagPageList(FindTagArticlePageListReqVO findTagArticlePageListReqVO) {
        Long current = findTagArticlePageListReqVO.getCurrent();
        Long size = findTagArticlePageListReqVO.getSize();
        // 标签 ID
        Long tagId = findTagArticlePageListReqVO.getId();

        // 判断该标签是否存在
        TagDO tagDO = tagMapper.selectById(tagId);
        if (Objects.isNull(tagDO)) {
            log.warn("==> 该标签不存在, tagId: {}", tagId);
            throw new BizException(ResultCodeEnum.TAG_NOT_EXIST);
        }

        // 先查询该标签下所有关联的文章 ID
        List<ArticleTagRelDO> articleTagRelDOS = articleTagRelMapper.selectByTagId(tagId);

        // 若该标签下未发布任何文章
        if (CollectionUtils.isEmpty(articleTagRelDOS)) {
            log.info("==> 该标签下还未发布任何文章, tagId: {}", tagId);
            return PageResult.success(null, null);
        }

        // 提取所有文章 ID
        List<Long> articleIds = articleTagRelDOS.stream().map(ArticleTagRelDO::getArticleId).collect(Collectors.toList());

        // 根据文章 ID 集合查询文章分页数据
        Page<ArticleDO> page = articleMapper.selectPageListByArticleIds(current, size, articleIds);
        List<ArticleDO> articleDOS = page.getRecords();

        // DO -> VO
        List<FindTagArticlePageListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(articleDOS)) {
            vos = articleDOS.stream()
                    .map(articleDO -> FindTagArticlePageListRspVO.builder()
                            .id(articleDO.getId())
                            .title(articleDO.getTitle())
                            .sourceType(articleDO.getSourceType())
                            .cover(articleDO.getCover())
                            .createDate(LocalDate.from(articleDO.getCreateTime()))
                            .build())
                    .collect(Collectors.toList());
        }
        return PageResult.success(page, vos);
    }

}
