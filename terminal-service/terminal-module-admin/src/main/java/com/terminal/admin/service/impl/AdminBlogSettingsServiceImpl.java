package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.terminal.admin.model.vo.blogsetting.FindBlogSettingsRspVo;
import com.terminal.admin.model.vo.blogsetting.UpdateBlogSettingsReqVO;
import com.terminal.admin.service.AdminBlogSettingsService;
import com.terminal.common.domain.entity.BlogSettingsDO;
import com.terminal.common.domain.mapper.BlogSettingsMapper;
import com.terminal.common.utils.Result;
import org.springframework.stereotype.Service;

/**
 * ClassName: AdminBlogSettingsServiceImpl
 * Package: com.terminal.weblog.admin.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-10 20:57
 * @Version 1.0
 */
@Service
public class AdminBlogSettingsServiceImpl extends ServiceImpl<BlogSettingsMapper, BlogSettingsDO> implements AdminBlogSettingsService {

    @Override
    public Result updateBlogSettings(UpdateBlogSettingsReqVO updateBlogSettingsReqVO) {
        BlogSettingsDO blogSettingsDO = new BlogSettingsDO().builder()
                .id(1L)
                .logo(updateBlogSettingsReqVO.getLogo())
                .name(updateBlogSettingsReqVO.getName())
                .author(updateBlogSettingsReqVO.getAuthor())
                .introduction(updateBlogSettingsReqVO.getIntroduction())
                .avatar(updateBlogSettingsReqVO.getAvatar())
                .giteeHomepage(updateBlogSettingsReqVO.getGiteeHomepage())
                .githubHomepage(updateBlogSettingsReqVO.getGithubHomepage())
                .csdnHomepage(updateBlogSettingsReqVO.getCsdnHomepage())
                .zhihuHomepage(updateBlogSettingsReqVO.getZhihuHomepage())
                .build();

        saveOrUpdate(blogSettingsDO);
        return Result.success();
    }

    /**
     * 获取博客设置详情
     * @return R
     */
    @Override
    public Result findDetail() {
        BlogSettingsDO settingsDO = this.getById(1L);
        FindBlogSettingsRspVo findBlogSettingsRspVo = new FindBlogSettingsRspVo(settingsDO);
        return Result.success(findBlogSettingsRspVo);
    }
}
