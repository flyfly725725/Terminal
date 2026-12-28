package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.admin.model.vo.category.AddCategoryReqVO;
import com.terminal.admin.service.AdminCategoryService;
import com.terminal.admin.model.vo.category.DeleteCategoryReqVO;
import com.terminal.admin.model.vo.category.FindCategoryPageListReqVO;
import com.terminal.admin.model.vo.category.FindCategoryPageListRspVO;
import com.terminal.common.domain.entity.ArticleCategoryRelDO;
import com.terminal.common.domain.entity.CategoryDO;
import com.terminal.common.domain.mapper.ArticleCategoryRelMapper;
import com.terminal.common.domain.mapper.CategoryMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.model.vo.SelectRspVO;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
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
public class AdminCategoryServiceImpl implements AdminCategoryService {

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private ArticleCategoryRelMapper articleCategoryRelMapper;

    /**
     * 新增分类。
     *
     * @param addCategoryReqVO 添加分类VO
     * @return 响应参数工具类
     */
    @Override
    public Result addCategory(AddCategoryReqVO addCategoryReqVO) {
        String name = addCategoryReqVO.getName();

        CategoryDO categoryDO = categoryMapper.selectByName(name);
        if (Objects.nonNull(categoryDO)) {
            log.warn("分类名称：{}，此分类已存在！", name);
            throw new BizException(ResultCodeEnum.CATEGORY_NAME_IS_EXISTED);
        }

        CategoryDO category = CategoryDO.builder()
                .name(name.trim())
                .build();
        categoryMapper.insert(category);

        return Result.success();
    }

    /**
     * 分类分页数据查询。
     *
     * @param findCategoryPageListReqVO 分页查询入参OV
     * @return 分页查询响应参数工具类
     */
    @Override
    public PageResult findCategoryList(FindCategoryPageListReqVO findCategoryPageListReqVO) {
        // 获取当前页、以及每页需要展示的数据数量
        Long current = findCategoryPageListReqVO.getCurrent();
        Long size = findCategoryPageListReqVO.getSize();

        // 分页对象(查询第几页、每页多少数据
        Page<CategoryDO> page = new Page<>(current, size);

        // 构建查询条件
        LambdaQueryWrapper<CategoryDO> wrapper = new LambdaQueryWrapper<>();

        String name = findCategoryPageListReqVO.getName();
        LocalDate startDate = findCategoryPageListReqVO.getStartDate();
        LocalDate endDate = findCategoryPageListReqVO.getEndDate();

        wrapper
                .like(StringUtils.isNotBlank(name), CategoryDO::getName, name)
                .ge(Objects.nonNull(startDate), CategoryDO::getCreateTime, startDate)
                .le(Objects.nonNull(endDate), CategoryDO::getCreateTime, endDate)
                .eq(CategoryDO::getIsDeleted, false)
                .orderByDesc(CategoryDO::getCreateTime);

        // 执行分页查询
        Page<CategoryDO> categoryDOPage = categoryMapper.selectPage(page, wrapper);

        List<CategoryDO> categoryDOS = categoryDOPage.getRecords();

        // DO 转 VO
        List<FindCategoryPageListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(categoryDOS)) {
            vos = categoryDOS.stream()
                    .map(categoryDO -> FindCategoryPageListRspVO.builder()
                            .id(categoryDO.getId())
                            .name(categoryDO.getName())
                            .createTime(categoryDO.getCreateTime())
                            .build())
                    .collect(Collectors.toList());
        }

        return PageResult.success(categoryDOPage, vos);
    }

    /**
     * 删除分类。
     *
     * @param deleteCategoryReqVO 删除分类入参VO
     * @return 响应参数工具类
     */
    @Override
    public Result deleteCategory(DeleteCategoryReqVO deleteCategoryReqVO) {
        Long id = deleteCategoryReqVO.getId();

        //采用逻辑假删除
        CategoryDO categoryDO = categoryMapper.selectById(id);

        if (Objects.isNull(categoryDO)) {
            log.warn("分类id：{}，此分类不存在！", id);
            throw new BizException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }

        // 校验该分类下是否已经有文章，若有，则提示需要先删除分类下所有文章，才能删除
        ArticleCategoryRelDO articleCategoryRelDO = articleCategoryRelMapper.selectOneByCategoryId(id);

        if (Objects.nonNull(articleCategoryRelDO)) {
            log.warn("此分类下有文章，无法删除：分类ID：{}", id);
            throw new BizException(ResultCodeEnum.CATEGORY_NOT_DELETE);
        }

        categoryDO.setIsDeleted(true);
        categoryDO.setUpdateTime(LocalDateTime.now());
        categoryMapper.updateById(categoryDO);
        return Result.success();
    }

    /**
     * 分类 Select 下拉列表数据查询。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findCategorySelectList() {
        LambdaQueryWrapper<CategoryDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CategoryDO::getIsDeleted, false);
        List<CategoryDO> categoryDOS = categoryMapper.selectList(wrapper);
        // DO 转 VO
        List<SelectRspVO> selectRspVOS = null;

        if (!CollectionUtils.isEmpty(categoryDOS)) {
            selectRspVOS = categoryDOS.stream()
                    .map(CategoryDO -> SelectRspVO.builder()
                            .label(CategoryDO.getName())
                            .value(CategoryDO.getId())
                            .build())
                    .collect(Collectors.toList());
        }
        return Result.success(selectRspVOS);
    }
}