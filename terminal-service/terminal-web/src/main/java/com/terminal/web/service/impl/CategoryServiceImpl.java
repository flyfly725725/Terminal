package com.terminal.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.terminal.web.model.vo.category.FindCategoryArticlePageListReqVO;
import com.terminal.web.model.vo.category.FindCategoryArticlePageListRspVO;
import com.terminal.web.model.vo.category.FindCategoryListRspVO;
import com.terminal.web.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ClassName: CategoryServiceImpl
 * Package: com.terminal.weblog.web.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-21 20:19
 * @Version 1.0
 */

@Service
@Slf4j
public class CategoryServiceImpl implements CategoryService {


    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private ArticleCategoryRelMapper articleCategoryRelMapper;
    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 查询分类列表。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findCategoryList() {
        LambdaQueryWrapper<CategoryDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CategoryDO::getIsDeleted, false)
                .orderByDesc(CategoryDO::getCreateTime);

        List<CategoryDO> categoryList = categoryMapper.selectList(wrapper);

        HashMap<Long, Long> sumByCategory = articleCategoryRelMapper.selectSumByCategory();

        List<FindCategoryListRspVO> vos = null;
        // 封装返回数据
        if (!CollectionUtils.isEmpty(categoryList)) {
            vos = categoryList.stream()
                    .map(category -> FindCategoryListRspVO.builder()
                            .id(category.getId())
                            .name(category.getName())
                            .count(sumByCategory.getOrDefault(category.getId(), 0L))
                            .build())
                    .sorted(Comparator.comparing(FindCategoryListRspVO::getCount).reversed())
                    .limit(5)
                    .collect(Collectors.toList());
        }

        return Result.success(vos);
    }

    /**
     * 查询分类文章分页数据。
     *
     * @param findCategoryArticlePageListReqVO 分类文章分页请求
     * @return 响应参数工具类
     */
    @Override
    public Result findCategoryArticlePageList(FindCategoryArticlePageListReqVO findCategoryArticlePageListReqVO) {
        Long current = findCategoryArticlePageListReqVO.getCurrent();
        Long size = findCategoryArticlePageListReqVO.getSize();
        Long categoryId = findCategoryArticlePageListReqVO.getId();

        CategoryDO categoryDO = categoryMapper.selectById(categoryId);

        if (Objects.isNull(categoryDO)) {
            log.warn("===>此分类不存在，categoryId:{}", categoryId);
            throw new BizException(ResultCodeEnum.CATEGORY_NAME_IS_EXISTED);
        }
        // 先查询该分类下所有关联的文章 ID
        List<ArticleCategoryRelDO> articleCategoryRelDOS = articleCategoryRelMapper.selectListByCategoryId(categoryId);

        // 若该分类下未发布任何文章
        if (CollectionUtils.isEmpty(articleCategoryRelDOS)) {
            log.info("==> 该分类下还未发布任何文章, categoryId: {}", categoryId);
            return PageResult.success(null, null);
        }
        List<Long> articleIds = articleCategoryRelDOS.stream().map(ArticleCategoryRelDO::getArticleId).collect(Collectors.toList());

        // 根据文章 ID 集合查询文章分页数据
        Page<ArticleDO> page = articleMapper.selectPageListByArticleIds(current, size, articleIds);
        List<ArticleDO> articleDOS = page.getRecords();

        // 封装数据
        // DO -> VO
        List<FindCategoryArticlePageListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(articleDOS)) {
            vos = articleDOS.stream()
                    .map(article -> FindCategoryArticlePageListRspVO.builder()
                            .id(article.getId())
                            .title(article.getTitle())
                            .sourceType(article.getSourceType())
                            .cover(article.getCover())
                            .createDate(LocalDate.from(article.getCreateTime()))
                            .build())
                    .collect(Collectors.toList());
        }

        return PageResult.success(page, vos);
    }
}
