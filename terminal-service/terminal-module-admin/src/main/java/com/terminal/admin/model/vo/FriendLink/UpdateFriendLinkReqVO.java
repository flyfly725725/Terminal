package com.terminal.admin.model.vo.FriendLink;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * ClassName: AddFriendLinkReqVO
 * Package: com.terminal.web.model.vo.FriendLink
 * Description:
 *
 * @Author: Smile
 * @Create: 26-4-8 17:09
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "更新友链入参VO")
public class UpdateFriendLinkReqVO {

    @NotNull(message = "友链id不能为空")
    private Long id;

    @NotBlank(message = "站点名称不能为空")
    private String name;

    @NotBlank(message = "站点链接不能为空")
    private String url;

    @NotBlank(message = "站点logo不能为空")
    private String logo;

    @Size(max = 200, message = "站点描述不能超过200字")
    private String description;

    private String email;
}
