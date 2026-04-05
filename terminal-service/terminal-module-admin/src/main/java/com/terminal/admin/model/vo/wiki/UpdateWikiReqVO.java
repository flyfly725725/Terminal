package com.terminal.admin.model.vo.wiki;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * ClassName: UpdateWikiReqVO
 * Package: com.terminal.admin.model.vo.wiki
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-17 20:50
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("更新知识库请求参数")
public class UpdateWikiReqVO {

    @NotBlank(message = "知识库封面不能为空！")
    private String cover;

    @NotNull(message = "知识库ID不能为空！")
    private Long id;

    @NotBlank(message = "知识库摘要不能为空！")
    private String summary;

    @NotBlank(message = "知识库标题不能为空！")
    @Length(min = 1, max = 30, message = "知识库标题长度不能超过30个字符！")
    private String title;
}
