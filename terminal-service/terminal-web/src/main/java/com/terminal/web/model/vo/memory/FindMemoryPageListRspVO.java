package com.terminal.web.model.vo.memory;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author smile
 * @create 26-6-22 14:26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("获取碎记列表返回参数VO")
public class FindMemoryPageListRspVO {

    private String recordTime;

    private List<FindMemoryRspVO> list;

}
