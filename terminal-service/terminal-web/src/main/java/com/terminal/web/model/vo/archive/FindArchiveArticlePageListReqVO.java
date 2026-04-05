package com.terminal.web.model.vo.archive;

import com.terminal.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import lombok.Builder;
import lombok.Data;

/**
 * ClassName: FindArchiveArticlePageListReqVO
 * Package: com.terminal.weblog.web.model.vo.archive
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-23 10:26
 * @Version 1.0
 */
@Data
@Builder
@ApiModel(value = "文章归档分页 VO")
public class FindArchiveArticlePageListReqVO extends BasePageQuery {

}
