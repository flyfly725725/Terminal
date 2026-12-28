package com.terminal.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.internet.MimeMessage;

/**
 * @author: Smile
 * @create: 26-4-9 17:13
 */
@Slf4j
@Component
public class MailUtil {

    @Value("${spring.mail.username}")
    private String from;

    @Autowired
    private JavaMailSender javaMailSender;

    /**
     * 向指定邮箱发送 HTML 格式邮件，并返回发送结果。
     *
     * @param to 收件人邮箱
     * @param title 标题
     * @param html HTML内容
     * @return 邮件是否发送成功
     */
    public boolean sendHtml(String to, String title, String html) {
        log.info("==> 开始发送邮件 ...");

        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

            // 邮件发送来源
            helper.setFrom(from);
            // 邮件发送目标
            helper.setTo(to);
            // 设置标题
            helper.setSubject(title);
            // 设置内容，内容是否为 html 格式，值为 true
            helper.setText(html, true);

            javaMailSender.send(mimeMessage);

            log.info("==> 邮件发送成功");
            return true;

        } catch (Exception e) {
            log.error("==> 发送邮件异常", e);
            return false;
        }
    }
}