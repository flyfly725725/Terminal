package com.terminal.admin.model.vo.tag;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * ClassName: DeleteTagReqVO
 * Package: com.terminal.weblog.admin.model.vo.tag
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-4 20:55
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "删除标签入参VO")
public class DeleteTagReqVO {

    @NotNull(message = "分类id不能为空")
    private Long id;


}
