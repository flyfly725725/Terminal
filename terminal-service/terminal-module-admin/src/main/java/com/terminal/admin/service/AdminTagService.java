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

    Result addTag(AddTagReqVO addTagReqVO);

    PageResult findTagList(FindTagPageListReqVO findTagPageListReqVO);

    Result deleteTag(DeleteTagReqVO deleteCategoryReqVO);

    Result SearchTag(SearchTagReqVO searchTagReqVO);

    Result findTagSelectList();
}
