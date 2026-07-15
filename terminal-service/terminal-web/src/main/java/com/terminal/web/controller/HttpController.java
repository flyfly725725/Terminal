package com.terminal.web.controller;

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

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping("/http")
@Slf4j
public class HttpController {

    @Autowired
    private HttpUtil httpUtil;

    @GetMapping("/kfc/vivo")
    public String kfcVivo(HttpServletRequest request) throws IOException {
        String ip = IpUtil.getIpAddress(request);
        log.info("kfc-vivo========>>>");
        log.info("kfc-vivo========>>>");
        String result = httpUtil.kfc();
        log.info(result);
        log.warn("kfc-IP" + ip);
        return result;
    }

    @GetMapping("/dog")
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

    @GetMapping("/black/stocking")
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
