package com.terminal.mp.model.vo.archive;

import com.terminal.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import lombok.Builder;
import lombok.Data;

/**
 * 小程序归档列表请求 VO
 */
@Data
@Builder
@ApiModel(value = "小程序归档列表请求 VO")
public class MpArchiveListReqVO extends BasePageQuery {
}
