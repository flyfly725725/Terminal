package com.terminal.web.markdown.provider;

import org.commonmark.node.Link;
import org.commonmark.node.Node;
import org.commonmark.renderer.html.AttributeProvider;

import java.util.Map;

/**
 * ClassName: NofollowLinkAttributeProvider
 * Package: com.terminal.weblog.web.markdown.provider
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-24 23:19
 * @Version 1.0
 */
public class NofollowLinkAttributeProvider implements AttributeProvider {

    /**
     * 网站域名（上线后需要改成自己的域名）
     */
    private final static String DOMAIN = "www.terminal.com";

    /**
     * 为 Markdown 链接补充 nofollow 等属性，控制渲染后的链接行为。
     *
     * @param node Markdown节点
     * @param tagName 标签名称
     * @param attributes HTML属性映射
     */
    @Override
    public void setAttributes(Node node, String tagName, Map<String, String> attributes) {
        if (node instanceof Link) {
            Link linkNode = (Link) node;
            // 获取链接地址
            String href = linkNode.getDestination();
            // 如果链接不是自己域名，则添加 rel="nofollow" 属性
            if (!href.contains(DOMAIN)) {
                attributes.put("rel", "nofollow");
            }
        }
    }
}
