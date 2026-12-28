package com.terminal.mp.service.impl;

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
import com.terminal.mp.model.vo.tag.MpTagArticleListReqVO;
import com.terminal.mp.service.MpTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 小程序标签 Service 实现类
 */
@Slf4j
@Service
public class MpTagServiceImpl implements MpTagService {

    @Resource
    private TagMapper tagMapper;

    @Resource
    private ArticleMapper articleMapper;

    @Resource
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
        if (tagList == null || tagList.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        // 组装 VO
        List<Map<String, Object>> vos = tagList.stream()
                .map(tag -> {
                    Map<String, Object> vo = new HashMap<>();
                    vo.put("id", tag.getId());
                    vo.put("name", tag.getName());
                    return vo;
                })
                .collect(Collectors.toList());

        return Result.success(vos);
    }

    /**
     * 获取标签下文章列表。
     *
     * @param reqVO 小程序标签文章列表请求 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findTagArticlePageList(MpTagArticleListReqVO reqVO) {
        Long tagId = reqVO.getId();

        // 判断标签是否存在
        TagDO tag = tagMapper.selectById(tagId);
        if (tag == null) {
            throw new BizException(ResultCodeEnum.TAG_NOT_EXIST);
        }

        // 查询该标签下所有关联的文章 ID
        List<ArticleTagRelDO> tagRels = articleTagRelMapper.selectByTagId(tagId);
        if (tagRels == null || tagRels.isEmpty()) {
            return PageResult.success(null, new ArrayList<>());
        }

        List<Long> articleIds = tagRels.stream()
                .map(ArticleTagRelDO::getArticleId)
                .collect(Collectors.toList());

        // 查询文章分页数据
        Page<ArticleDO> page = articleMapper.selectPageListByArticleIds(
                reqVO.getCurrent(), reqVO.getSize(), articleIds
        );

        // 组装 VO
        List<Map<String, Object>> vos = page.getRecords().stream()
                .map(article -> {
                    Map<String, Object> vo = new HashMap<>();
                    vo.put("id", article.getId());
                    vo.put("title", article.getTitle());
                    vo.put("cover", article.getCover());
                    vo.put("createTime", article.getCreateTime());
                    return vo;
                })
                .collect(Collectors.toList());

        return PageResult.success(page, vos);
    }
}
