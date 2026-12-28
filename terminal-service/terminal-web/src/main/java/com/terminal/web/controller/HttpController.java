package com.terminal.web.controller;

import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.HttpUtil;
import com.terminal.common.utils.IpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping("/http")
@Slf4j
public class HttpController {

    @Autowired
    private HttpUtil httpUtil;

    /**
     * 转发外部 KFC 文案接口的响应，并记录请求来源IP。
     *
     * @param request HTTP请求
     * @return 外部接口返回的KFC文案
     */
    @GetMapping("/kfc/vivo")
    @RateLimiter(key = "http:kfc:vivo", time = 60, count = 10, failOpen = false)
    public String kfcVivo(HttpServletRequest request) throws IOException {
        String ip = IpUtil.getIpAddress(request);
        log.info("kfc-vivo========>>>");
        log.info("kfc-vivo========>>>");
        String result = httpUtil.kfc();
        log.info(result);
        log.warn("kfc-IP" + ip);
        return result;
    }

    /**
     * 转发外部文案接口的响应，并记录请求来源IP。
     *
     * @param request HTTP请求
     * @return 外部接口返回的文案
     */
    @GetMapping("/dog")
    @RateLimiter(key = "http:dog", time = 60, count = 10, failOpen = false)
    public String dog(HttpServletRequest request) throws IOException {
        String ip = IpUtil.getIpAddress(request);
        System.out.println("IP:" + ip);
        log.info(ip);
        log.info("dog========>>>");
        log.info("dog========>>>");
        String result = httpUtil.dog();
        log.info(result);
        return result;
    }

    /**
     * 读取外部图片并以图片响应返回前台。
     *
     * @param request HTTP请求
     * @return 包含图片字节和响应头的HTTP响应
     */
    @GetMapping("/black/stocking")
    @RateLimiter(key = "http:black:stocking", time = 60, count = 10, failOpen = false)
    public ResponseEntity<byte[]> blackStocking(HttpServletRequest request) {
        String ip = IpUtil.getIpAddress(request);
        log.info(ip);
        log.info("blackStocking========>>>");
        byte[] data = null;
        try {
            data = httpUtil.blackStocking();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("image/webp"));
        headers.setContentLength(data.length);

        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }
}
