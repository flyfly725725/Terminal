package com.terminal.web.markdown.renderer;

import org.apache.commons.lang3.StringUtils;
import org.commonmark.ext.image.attributes.ImageAttributes;
import org.commonmark.node.Image;
import org.commonmark.node.Node;
import org.commonmark.renderer.NodeRenderer;
import org.commonmark.renderer.html.HtmlNodeRendererContext;
import org.commonmark.renderer.html.HtmlWriter;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;

/**
 * ClassName: ImageNodeRenderer
 * Package: com.terminal.weblog.web.markdown.renderer
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-24 23:22
 * @Version 1.0
 */
public class ImageNodeRenderer implements NodeRenderer {

    private final HtmlWriter html;

    /**
     * 图片宽度
     */
    private final static String KEY_WIDTH = "width";
    /**
     * 图片高度
     */
    private final static String KEY_HEIGHT = "height";


    public ImageNodeRenderer(HtmlNodeRendererContext context) {
        this.html = context.getWriter();
    }

    /**
     * 声明由当前渲染器处理的 Markdown 图片节点。
     *
     * @return 当前渲染器处理的图片节点类型集合
     */
    @Override
    public Set<Class<? extends Node>> getNodeTypes() {
        // 指定想要自定义渲染的节点，这里指定为图片 Image
        return Collections.singleton(Image.class);
    }

    /**
     * 将 Markdown 图片节点渲染为带尺寸和说明的 HTML。
     *
     * @param node Markdown节点
     */
    @Override
    public void render(Node node) {
        // We only handle one type as per getNodeTypes, so we can just cast it here.
        Image img = (Image) node;
        html.line();
        // 图片链接
        String imgUrl = img.getDestination();
        // 图片描述
        String imgTitle = img.getTitle();

        // 拼接 HTML 结构
        StringBuilder sb = new StringBuilder("<img src=\"");
        sb.append(imgUrl);
        sb.append("\"");

        // 添加 title="图片标题" alt="图片标题" 属性
        if (StringUtils.isNotBlank(imgTitle)) {
            sb.append(String.format(" title=\"%s\" alt=\"%s\"", imgTitle, imgTitle));
        }
        if (StringUtils.isNotBlank(imgTitle)) {
            // 图文下方文字
            sb.append(String.format("<span class=\"image-caption\">%s</span>", imgTitle));
        }

        // 图片宽高
        Node lastChild = node.getLastChild();
        if (Objects.nonNull(lastChild) && lastChild instanceof ImageAttributes) {
            ImageAttributes imageAttributes = (ImageAttributes) lastChild;
            if (Objects.nonNull(imageAttributes) && !CollectionUtils.isEmpty(imageAttributes.getAttributes())) {
                String width = imageAttributes.getAttributes().get(KEY_WIDTH);
                String height = imageAttributes.getAttributes().get(KEY_HEIGHT);
                sb.append(StringUtils.isBlank(width) ? "" : (" " + KEY_WIDTH + "=\"" + width + "\""));
                sb.append(StringUtils.isBlank(height) ? "" : (" " + KEY_HEIGHT + "=\"" + height + "\""));
            }
        }
        sb.append(">");

        if (StringUtils.isNotBlank(imgTitle)) {
            // 图文下方文字
            sb.append(String.format("<span>%s</span>", imgTitle));
        }

        // 设置 HTML 内容
        html.raw(sb.toString());
        html.line();
    }

}
