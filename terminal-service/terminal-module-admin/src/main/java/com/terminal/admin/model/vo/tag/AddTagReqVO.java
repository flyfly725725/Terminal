package com.terminal.admin.model.vo.tag;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * ClassName: AddCategoryReqVO
 * Package: com.terminal.weblog.admin.model.vo.category
 * Description:
 *
 * @Author: Smile
 * @Create: 25-7-19 23:44
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "添加标签VO")
public class AddTagReqVO {

    @NotBlank(message = "标签名称不能为空")
    @Size(max = 10, message = "标签名称不能超过10个字")
    private String name;

}
