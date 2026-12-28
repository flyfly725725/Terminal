package com.terminal.mp.model.vo.archive;

import com.terminal.common.model.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 小程序归档列表请求 VO
 */
@Data
@Builder
@Schema(description = "小程序归档列表请求 VO")
public class MpArchiveListReqVO extends BasePageQuery {
}
