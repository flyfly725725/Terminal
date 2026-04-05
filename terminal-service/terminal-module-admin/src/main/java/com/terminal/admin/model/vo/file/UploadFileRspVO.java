package com.terminal.admin.model.vo.file;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: UploadFileRspVO
 * Package: com.terminal.weblog.admin.model.vo.file
 * Description:
 * 文件上传VO
 * @Author: Smile
 * @Create: 25-8-10 11:26
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UploadFileRspVO {


    /**
     * 文件访问链接
     */
    private String url;

}
