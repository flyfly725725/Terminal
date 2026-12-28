package com.terminal.mp.service.impl;

import com.terminal.common.domain.entity.BlogSettingsDO;
import com.terminal.common.domain.mapper.BlogSettingsMapper;
import com.terminal.common.utils.Result;
import com.terminal.mp.service.MpSettingsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 小程序博客设置 Service 实现类
 */
@Slf4j
@Service
public class MpSettingsServiceImpl implements MpSettingsService {

    @Resource
    private BlogSettingsMapper blogSettingsMapper;

    /**
     * 获取博客设置详情。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findDetail() {
        BlogSettingsDO settings = blogSettingsMapper.selectById(1L);
        if (settings == null) {
            return Result.success(new HashMap<>());
        }

        Map<String, Object> vo = new HashMap<>();
        vo.put("logo", settings.getLogo());
        vo.put("name", settings.getName());
        vo.put("author", settings.getAuthor());
        vo.put("introduction", settings.getIntroduction());
        vo.put("avatar", settings.getAvatar());
        vo.put("githubHomepage", settings.getGithubHomepage());
        vo.put("csdnHomepage", settings.getCsdnHomepage());
        vo.put("giteeHomepage", settings.getGiteeHomepage());
        vo.put("zhihuHomepage", settings.getZhihuHomepage());

        return Result.success(vo);
    }
}
