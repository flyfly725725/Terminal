package com.terminal.monitor.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.CategoryDO;
import com.terminal.common.domain.entity.MemoryDO;
import com.terminal.common.domain.entity.TagDO;
import com.terminal.common.domain.entity.WikiDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.CategoryMapper;
import com.terminal.common.domain.mapper.MemoryMapper;
import com.terminal.common.domain.mapper.TagMapper;
import com.terminal.common.domain.mapper.WikiMapper;
import com.terminal.common.enums.ConstantEnum;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.monitor.model.command.MonitorEventCommand;
import com.terminal.monitor.service.MonitorPageResolver;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MonitorPageResolverImpl implements MonitorPageResolver {

    private static final Map<String, String> STATIC_TITLES = Map.ofEntries(
            Map.entry("HOME", "首页"),
            Map.entry("WIKI_LIST", "知识库"),
            Map.entry("WIKI", "知识库"),
            Map.entry("MEMORY_LIST", "碎记"),
            Map.entry("CHANGELOG", "更新日志"),
            Map.entry("ARCHIVE", "归档"),
            Map.entry("CATEGORY", "分类"),
            Map.entry("TAG", "标签"),
            Map.entry("FRIEND_LINK", "友链"),
            Map.entry("SEARCH", "搜索"),
            Map.entry("LOGIN", "登录"),
            Map.entry("USER_INTERACTION", "我的互动"),
            Map.entry("USER_MESSAGE", "消息中心"),
            Map.entry("ADMIN", "管理后台"),
            Map.entry("CREATOR", "创作者中心"),
            Map.entry("NOT_FOUND", "404"),
            Map.entry("OTHER", "其他页面")
    );

    private final ArticleMapper articleMapper;
    private final WikiMapper wikiMapper;
    private final MemoryMapper memoryMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;

    public MonitorPageResolverImpl(ArticleMapper articleMapper, WikiMapper wikiMapper, MemoryMapper memoryMapper,
                                   CategoryMapper categoryMapper, TagMapper tagMapper) {
        this.articleMapper = articleMapper;
        this.wikiMapper = wikiMapper;
        this.memoryMapper = memoryMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
    }

    /**
     * 批量查询文章、知识库和碎记标题，避免逐条查询产生 N+1。
     *
     * @param events 监控事件采集命令列表
     * @return 文章、知识库和碎记标题映射
     */
    @Override
    public Map<String, String> resolveTitles(List<MonitorEventCommand> events) {
        Map<String, String> result = new HashMap<>();
        Set<Long> articleIds = longIds(events, Set.of("ARTICLE", "WIKI_ARTICLE"));
        Set<Long> wikiIds = longIds(events, Collections.singleton("WIKI"));
        Set<Long> categoryIds = longIds(events, Collections.singleton("CATEGORY"));
        Set<Long> tagIds = longIds(events, Collections.singleton("TAG"));
        Set<String> memoryIds = events.stream().filter(event -> "MEMORY".equals(event.getPageType()))
                .map(MonitorEventCommand::getContentId).filter(Objects::nonNull).collect(Collectors.toSet());

        if (!articleIds.isEmpty()) {
            articleMapper.selectList(Wrappers.<ArticleDO>lambdaQuery().in(ArticleDO::getId, articleIds)
                            .eq(ArticleDO::getIsDeleted, false)
                            .eq(ArticleDO::getStatus, ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode()))
                    .forEach(item -> {
                        result.put(key("ARTICLE", item.getId().toString()), item.getTitle());
                        result.put(key("WIKI_ARTICLE", item.getId().toString()), item.getTitle());
                    });
        }
        if (!wikiIds.isEmpty()) {
            wikiMapper.selectList(Wrappers.<WikiDO>lambdaQuery().in(WikiDO::getId, wikiIds)
                            .eq(WikiDO::getIsDeleted, false).eq(WikiDO::getIsPublish, true))
                    .forEach(item -> result.put(key("WIKI", item.getId().toString()), item.getTitle()));
        }
        if (!memoryIds.isEmpty()) {
            memoryMapper.selectList(Wrappers.<MemoryDO>lambdaQuery().in(MemoryDO::getId, memoryIds)
                            .eq(MemoryDO::getIsDeleted, ConstantEnum.DATABASE_NOT_DELETE.getCode()))
                    .forEach(item -> result.put(key("MEMORY", item.getId()), item.getTitle()));
        }
        if (!categoryIds.isEmpty()) {
            categoryMapper.selectList(Wrappers.<CategoryDO>lambdaQuery().in(CategoryDO::getId, categoryIds)
                            .eq(CategoryDO::getIsDeleted, false))
                    .forEach(item -> result.put(key("CATEGORY", item.getId().toString()), item.getName()));
        }
        if (!tagIds.isEmpty()) {
            tagMapper.selectList(Wrappers.<TagDO>lambdaQuery().in(TagDO::getId, tagIds)
                            .eq(TagDO::getIsDeleted, false))
                    .forEach(item -> result.put(key("TAG", item.getId().toString()), item.getName()));
        }
        return result;
    }

    /**
     * 优先使用后端权威标题，无法解析时回退到页面类型名称。
     *
     * @param event 监控事件采集命令
     * @param resolvedTitles 已解析的页面标题映射
     * @return 权威内容标题或页面类型名称
     */
    @Override
    public String resolveTitle(MonitorEventCommand event, Map<String, String> resolvedTitles) {
        if (event.getContentId() != null) {
            String title = resolvedTitles.get(key(event.getPageType(), event.getContentId()));
            if (title != null && !title.isBlank()) {
                return title;
            }
        }
        return STATIC_TITLES.getOrDefault(event.getPageType(), "内容不可用");
    }

    /**
     * 收集指定页面类型中可解析为长整型的内容标识。
     *
     * @param events 监控事件采集命令列表
     * @param pageTypes 页面类型集合
     * @return 收集指定页面类型中可解析为长整型的内容标识集合
     */
    private Set<Long> longIds(List<MonitorEventCommand> events, Set<String> pageTypes) {
        return events.stream().filter(event -> pageTypes.contains(event.getPageType()))
                .map(MonitorEventCommand::getContentId).filter(Objects::nonNull).map(this::parseLong)
                .filter(Objects::nonNull).collect(Collectors.toSet());
    }

    /**
     * 安全解析内容标识，非法值返回空。
     *
     * @param value 待处理值
     * @return 长整型内容ID，无法解析时为空
     */
    private Long parseLong(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /**
     * 构造页面类型和内容标识组成的标题映射键。
     *
     * @param pageType 页面类型
     * @param contentId 内容ID
     * @return 页面类型和内容标识组成的标题映射键
     */
    private String key(String pageType, String contentId) {
        return pageType + ":" + contentId;
    }
}
