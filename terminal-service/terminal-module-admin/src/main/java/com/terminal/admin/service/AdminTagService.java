package com.terminal.admin.service;

import com.terminal.admin.model.vo.tag.AddTagReqVO;
import com.terminal.admin.model.vo.tag.DeleteTagReqVO;
import com.terminal.admin.model.vo.tag.FindTagPageListReqVO;
import com.terminal.admin.model.vo.tag.SearchTagReqVO;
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
public interface AdminTagService {

    /**
     * 校验名称唯一性后新增文章标签。
     *
     * @param addTagReqVO 添加标签VO
     * @return 响应参数工具类
     */
    Result addTag(AddTagReqVO addTagReqVO);

    /**
     * 按名称和创建日期查询未删除标签的分页数据。
     *
     * @param findTagPageListReqVO 查询标签分页数据入参 VO
     * @return 分页查询响应参数工具类
     */
    PageResult findTagList(FindTagPageListReqVO findTagPageListReqVO);

    /**
     * 校验标签存在且没有文章关联后进行逻辑删除。
     *
     * @param deleteCategoryReqVO 删除标签入参VO
     * @return 响应参数工具类
     */
    Result deleteTag(DeleteTagReqVO deleteCategoryReqVO);

    /**
     * 按关键字查询可供文章编辑选择的标签。
     *
     * @param searchTagReqVO 模糊查询标签下拉列表数据获取入参VO
     * @return 响应参数工具类
     */
    Result SearchTag(SearchTagReqVO searchTagReqVO);

    /**
     * 读取未删除标签，组装文章编辑所需的下拉选项。
     *
     * @return 响应参数工具类
     */
    Result findTagSelectList();
}
