package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.archive.FindArchiveArticlePageListReqVO;
import com.terminal.web.service.ArchiveService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: ArchiveController
 * Package: com.terminal.weblog.web.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-23 10:24
 * @Version 1.0
 */

@RestController
@RequestMapping("/archive")
@Tag(name = "文章归档")
public class ArchiveController {


    @Autowired
    private ArchiveService archiveService;

    /**
     * 获取文章归档分页数据。
     *
     * @param findArchiveArticlePageListReqVO 文章归档分页 VO
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "获取文章归档分页数据")
    @ApiOperationLog(description = "获取文章归档分页数据")
    @RateLimiter(key = "archive:list", time = 60, count = 60)
    public Result findArchivePageList(
            @RequestBody FindArchiveArticlePageListReqVO findArchiveArticlePageListReqVO) {
        return archiveService.findArchivePageList(findArchiveArticlePageListReqVO);
    }
}
