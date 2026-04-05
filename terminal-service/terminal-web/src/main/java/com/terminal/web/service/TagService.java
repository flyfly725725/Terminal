package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.tag.FindTagArticlePageListReqVO;

/**
 * ClassName: TagService
 * Package: com.terminal.weblog.web.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-21 20:28
 * @Version 1.0
 */
public interface TagService {

    Result findTagList();

    Result findTagPageList(FindTagArticlePageListReqVO findTagArticlePageListReqVO);
}
