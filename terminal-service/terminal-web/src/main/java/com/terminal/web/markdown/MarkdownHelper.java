package com.terminal.web.markdown;


import com.terminal.web.markdown.provider.NofollowLinkAttributeProvider;
import com.terminal.web.markdown.renderer.ImageNodeRenderer;
import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.ext.heading.anchor.HeadingAnchorExtension;
import org.commonmark.ext.image.attributes.ImageAttributesExtension;
import org.commonmark.ext.task.list.items.TaskListItemsExtension;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.util.Arrays;
import java.util.List;

/**
 * ClassName: MarkdownHelper
 * Package: com.terminal.weblog.web.markdown
 * Description:
 * Markdown 转换器工具类
 * @Author: Smile
 * @Create: 25-8-24 22:55
 * @Version 1.0
 */
public class MarkdownHelper {

    /**
     * Markdown 解析器
     */
    private final static Parser PARSER;
    /**
     * HTML 渲染器
     */
    private final static HtmlRenderer HTML_RENDERER;
    /**
     * 初始化
     */
    static {
        // Markdown 拓展
        List<Extension> extensions = Arrays.asList(
                // 表格拓展
                TablesExtension.create(),
                // 标题锚定
                HeadingAnchorExtension.create(),
                // 图片宽高
                ImageAttributesExtension.create(),
                // 任务列表
                TaskListItemsExtension.create()
        );

        PARSER = Parser.builder().extensions(extensions).build();
        HTML_RENDERER = HtmlRenderer.builder()
                .extensions(extensions)
                .attributeProviderFactory(context -> new NofollowLinkAttributeProvider())
                .nodeRendererFactory(context -> new ImageNodeRenderer(context))
                .build();
    }



    /**
     * Markdown 转换为 HTML。
     *
     * @param markdown Markdown 字符串
     * @return HTML 字符串
     */
    public static String convertMarkdown2Html(String markdown) {
        Node document = PARSER.parse(markdown);
        return HTML_RENDERER.render(document);
    }


    /**
     * 在本地运行 Markdown 内容渲染示例。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        String markdown = "This is *Sparta*";
        System.out.println(MarkdownHelper.convertMarkdown2Html(markdown));
    }
}
