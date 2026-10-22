package com.terminal.admin.service;

import com.terminal.admin.model.vo.blogsetting.UpdateBlogSettingsReqVO;
import com.terminal.common.utils.Result;

/**
 * ClassName: AdminBlogSettingsService
 * Package: com.terminal.weblog.admin.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-10 20:56
 * @Version 1.0
 */
public interface AdminBlogSettingsService {

    /**
     * 更新博客设置。
     *
     * @param updateBlogSettingsReqVO  博客基础信息修改 VO
     * @return 响应参数工具类
     */
    Result updateBlogSettings(UpdateBlogSettingsReqVO updateBlogSettingsReqVO);

    /**
     * 获取博客设置详情。
     *
     * @return 响应参数工具类
     */
    Result findDetail();

    /**
     * 查询可用于关于我页面的已发布文章。
     *
     * @return 文章标题与 ID 列表
     */
    Result findAboutArticleSelectList();
}
