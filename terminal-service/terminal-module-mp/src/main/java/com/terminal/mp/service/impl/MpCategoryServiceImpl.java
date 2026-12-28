package com.terminal.mp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ArticleCategoryRelDO;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.CategoryDO;
import com.terminal.common.domain.mapper.ArticleCategoryRelMapper;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.CategoryMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.category.MpCategoryArticleListReqVO;
import com.terminal.mp.service.MpCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 小程序分类 Service 实现类
 */
@Slf4j
@Service
public class MpCategoryServiceImpl implements MpCategoryService {

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private ArticleCategoryRelMapper articleCategoryRelMapper;

    @Resource
    private ArticleMapper articleMapper;

    /**
     * 获取分类列表。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findCategoryList() {
        LambdaQueryWrapper<CategoryDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CategoryDO::getIsDeleted, false)
                .orderByDesc(CategoryDO::getCreateTime);

        List<CategoryDO> categoryList = categoryMapper.selectList(wrapper);
        if (categoryList == null || categoryList.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        // 查询每个分类的文章数量
        Map<Long, Long> sumByCategory = articleCategoryRelMapper.selectSumByCategory();

        // 组装 VO
        List<Map<String, Object>> vos = categoryList.stream()
                .map(category -> {
                    Map<String, Object> vo = new HashMap<>();
                    vo.put("id", category.getId());
                    vo.put("name", category.getName());
                    vo.put("count", sumByCategory.getOrDefault(category.getId(), 0L));
                    return vo;
                })
                .collect(Collectors.toList());

        return Result.success(vos);
    }

    /**
     * 获取分类下文章列表。
     *
     * @param reqVO 小程序分类文章列表请求 VO
     * @return 响应参数工具类
     */
    @Override
    public Result findCategoryArticlePageList(MpCategoryArticleListReqVO reqVO) {
        Long categoryId = reqVO.getId();

        // 判断分类是否存在
        CategoryDO category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BizException(ResultCodeEnum.CATEGORY_NAME_IS_EXISTED);
        }

        // 查询该分类下所有关联的文章 ID
        List<ArticleCategoryRelDO> categoryRels = articleCategoryRelMapper.selectListByCategoryId(categoryId);
        if (categoryRels == null || categoryRels.isEmpty()) {
            return PageResult.success(null, new ArrayList<>());
        }

        List<Long> articleIds = categoryRels.stream()
                .map(ArticleCategoryRelDO::getArticleId)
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
