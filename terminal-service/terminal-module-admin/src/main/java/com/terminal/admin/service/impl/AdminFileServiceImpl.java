package com.terminal.admin.service.impl;

import com.terminal.admin.model.vo.file.UploadFileRspVO;
import com.terminal.admin.service.AdminFileService;
import com.terminal.admin.utils.MinioUtil;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;

/**
 * ClassName: AdminFileServiceImpl
 * Package: com.terminal.weblog.admin.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-10 11:27
 * @Version 1.0
 */

@Service
@Slf4j
public class AdminFileServiceImpl implements AdminFileService {

    @Resource
    private MinioUtil minioUtil;

    /**
     * 上传文件。
     *
     * @param file 上传文件
     * @return 响应参数工具类
     */
    @Override
    public Result uploadFile(MultipartFile file) {
        try {

            String url = minioUtil.uploadFile(file);

            return Result.success(UploadFileRspVO.builder().url(url).build());
        } catch (Exception e) {
            log.error(" ==> 上传文件至minio出错：{}", e);
            //抛异常
            throw new BizException(ResultCodeEnum.UPLOAD_FILE_ERROR);
        }
    }
}
