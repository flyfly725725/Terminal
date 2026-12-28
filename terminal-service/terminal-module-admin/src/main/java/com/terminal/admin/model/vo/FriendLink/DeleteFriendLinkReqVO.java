package com.terminal.admin.model.vo.FriendLink;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 删除友链入参VO。
 *
 * @author : Smile
 * @create : 26-4-8 20:49
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "删除友链入参VO")
public class DeleteFriendLinkReqVO {

    @NotNull(message = "友链id不能为空")
    private Long id;


}
