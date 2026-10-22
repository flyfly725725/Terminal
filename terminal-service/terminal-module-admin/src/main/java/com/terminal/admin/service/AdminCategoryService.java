package com.terminal.admin.service;

import com.terminal.admin.model.vo.category.AddCategoryReqVO;
import com.terminal.admin.model.vo.category.DeleteCategoryReqVO;
import com.terminal.admin.model.vo.category.FindCategoryPageListReqVO;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;

/**
 * ClassName: AdminCategoryService
 * Package: com.terminal.weblog.admin.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-7-19 23:47
 * @Version 1.0
 */
public interface AdminCategoryService {

    /**
     * 添加分类。
     *
     * @param addCategoryReqVO 添加分类VO
     * @return 响应参数工具类
     */
    Result addCategory(AddCategoryReqVO addCategoryReqVO);


    /**
     * 分类分页数据查询。
     *
     * @param findCategoryPageListReqVO 分页查询入参OV
     * @return 分页查询响应参数工具类
     */
    PageResult findCategoryList(FindCategoryPageListReqVO findCategoryPageListReqVO);

    /**
     * 删除分类。
     *
     * @param deleteCategoryReqVO 删除分类入参VO
     * @return 响应参数工具类
     */
    Result deleteCategory(DeleteCategoryReqVO deleteCategoryReqVO);

    /**
     * 分类 Select 下拉列表数据查询。
     *
     * @return 响应参数工具类
     */
    Result findCategorySelectList();
}
