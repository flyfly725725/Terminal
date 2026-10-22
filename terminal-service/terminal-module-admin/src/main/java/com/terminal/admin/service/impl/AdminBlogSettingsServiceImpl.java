package com.terminal.admin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.terminal.admin.model.vo.blogsetting.FindBlogSettingsRspVo;
import com.terminal.admin.model.vo.blogsetting.UpdateBlogSettingsReqVO;
import com.terminal.admin.service.AdminBlogSettingsService;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.BlogSettingsDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.BlogSettingsMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.model.vo.SelectRspVO;
import com.terminal.common.utils.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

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

    @Resource
    private ArticleMapper articleMapper;

    /**
     * 更新博客设置。
     *
     * @param updateBlogSettingsReqVO  博客基础信息修改 VO
     * @return 响应参数工具类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateBlogSettings(UpdateBlogSettingsReqVO updateBlogSettingsReqVO) {
        Long aboutId = updateBlogSettingsReqVO.getAboutId();
        if (aboutId != null) {
            ArticleDO article = articleMapper.selectById(aboutId);
            if (aboutId >= 0 || article == null || Boolean.TRUE.equals(article.getIsDeleted())
                    || !Objects.equals(article.getStatus(), ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode())) {
                throw new BizException(ResultCodeEnum.ARTICLE_NOT_AVAILABLE);
            }
        }
        BlogSettingsDO blogSettingsDO = new BlogSettingsDO().builder()
                .id(1L)
                .logo(updateBlogSettingsReqVO.getLogo())
                .name(updateBlogSettingsReqVO.getName())
                .author(updateBlogSettingsReqVO.getAuthor())
                .introduction(updateBlogSettingsReqVO.getIntroduction())
                .avatar(updateBlogSettingsReqVO.getAvatar())
                .aboutId(aboutId)
                .giteeHomepage(updateBlogSettingsReqVO.getGiteeHomepage())
                .githubHomepage(updateBlogSettingsReqVO.getGithubHomepage())
                .csdnHomepage(updateBlogSettingsReqVO.getCsdnHomepage())
                .zhihuHomepage(updateBlogSettingsReqVO.getZhihuHomepage())
                .build();

        saveOrUpdate(blogSettingsDO);
        if (aboutId == null) {
            baseMapper.update(null, Wrappers.<BlogSettingsDO>lambdaUpdate()
                    .eq(BlogSettingsDO::getId, 1L)
                    .set(BlogSettingsDO::getAboutId, null));
        }
        return Result.success();
    }

    /**
     * 获取博客设置详情。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findDetail() {
        BlogSettingsDO settingsDO = this.getById(1L);
        FindBlogSettingsRspVo findBlogSettingsRspVo = new FindBlogSettingsRspVo(settingsDO);
        return Result.success(findBlogSettingsRspVo);
    }

    /**
     * 提供负 ID 的已发布文章供后台关联关于我页面。
     *
     * @return 响应参数工具类
     */
    @Override
    public Result findAboutArticleSelectList() {
        List<SelectRspVO> options = articleMapper.selectList(Wrappers.<ArticleDO>lambdaQuery()
                        .select(ArticleDO::getId, ArticleDO::getTitle)
                        .lt(ArticleDO::getId, 0L)
                        .eq(ArticleDO::getIsDeleted, false)
                        .eq(ArticleDO::getStatus, ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode())
                        .orderByDesc(ArticleDO::getId))
                .stream()
                .map(article -> SelectRspVO.builder().label(article.getTitle()).value(article.getId()).build())
                .collect(Collectors.toList());
        return Result.success(options);
    }
}
