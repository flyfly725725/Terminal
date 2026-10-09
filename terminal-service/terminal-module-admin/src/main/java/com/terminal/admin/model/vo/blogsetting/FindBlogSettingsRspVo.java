package com.terminal.admin.model.vo.blogsetting;

import com.terminal.common.domain.entity.BlogSettingsDO;
import lombok.Data;

/**
 * ClassName: FindBlogSettingsRspVo
 * Package: com.terminal.weblog.admin.model.vo.blogsetting
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-12 21:04
 * @Version 1.0
 */

@Data
public class FindBlogSettingsRspVo {

    /**
     * 博客logo
     */
    private String logo;

    /**
     * 名称
     */
    private String name;

    /**
     *
     */
    private String author;

    private String introduction;

    private String avatar;

    private Long aboutId;

    private String githubHomepage;

    private String csdnHomepage;

    private String giteeHomepage;

    private String zhihuHomepage;

    public FindBlogSettingsRspVo(BlogSettingsDO blogSettingsDO){
        this.logo = blogSettingsDO.getLogo();
        this.name = blogSettingsDO.getName();
        this.author = blogSettingsDO.getAuthor();
        this.introduction = blogSettingsDO.getIntroduction();
        this.avatar = blogSettingsDO.getAvatar();
        this.aboutId = blogSettingsDO.getAboutId();
        this.githubHomepage = blogSettingsDO.getGithubHomepage();
        this.csdnHomepage = blogSettingsDO.getCsdnHomepage();
        this.giteeHomepage = blogSettingsDO.getGiteeHomepage();
        this.zhihuHomepage = blogSettingsDO.getZhihuHomepage();
    }
}
