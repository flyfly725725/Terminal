package com.terminal.web.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.terminal.common.domain.entity.BlogSettingsDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.BlogSettingsMapper;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.utils.Result;
import com.terminal.web.service.BlogSettingsService;
import com.terminal.web.model.vo.setting.FindBlogSettingsDetailRspVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * ClassName: BlogSettingsServiceImpl
 * Package: com.terminal.weblog.web.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-21 20:53
 * @Version 1.0
 */
@Service
@Slf4j
public class BlogSettingsServiceImpl implements BlogSettingsService {

    @Autowired
    private BlogSettingsMapper blogSettingsMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 获取博客设置详情。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findDetail() {
        BlogSettingsDO blogSettingsDO = blogSettingsMapper.selectById(1L);

        FindBlogSettingsDetailRspVO built = FindBlogSettingsDetailRspVO.builder()
                .logo(blogSettingsDO.getLogo())
                .name(blogSettingsDO.getName())
                .author(blogSettingsDO.getAuthor())
                .introduction(blogSettingsDO.getIntroduction())
                .avatar(blogSettingsDO.getAvatar())
                .aboutId(blogSettingsDO.getAboutId())
                .githubHomepage(blogSettingsDO.getGithubHomepage())
                .csdnHomepage(blogSettingsDO.getCsdnHomepage())
                .giteeHomepage(blogSettingsDO.getGiteeHomepage())
                .zhihuHomepage(blogSettingsDO.getZhihuHomepage())
                .build();

        if (StpUtil.isLogin()) {
            SysUserDO currentUser = sysUserMapper.selectById(StpUtil.getLoginIdAsString());
            if (currentUser != null) {
                built.setAvatar(currentUser.getAvatar());
                built.setAuthor(currentUser.getNickName());
                built.setIntroduction(currentUser.getRemark());
            }
        }

        return Result.success(built);
    }
}
