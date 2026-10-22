package com.terminal.admin.service;

import com.terminal.common.utils.Result;
import org.springframework.web.multipart.MultipartFile;

/**
 * ClassName: AdminFileService
 * Package: com.terminal.weblog.admin.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-10 11:27
 * @Version 1.0
 */
public interface AdminFileService {

    /**
     * 上传文件。
     *
     * @param file 上传文件
     * @return 响应参数工具类
     */
    Result uploadFile(MultipartFile file);

}
