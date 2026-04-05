package com.terminal.web.model.vo.tag;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: FindTagListRspVO
 * Package: com.terminal.weblog.web.model.vo.tag
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-17 20:21
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindTagListRspVO {

    private Long id;

    private String name;

}
