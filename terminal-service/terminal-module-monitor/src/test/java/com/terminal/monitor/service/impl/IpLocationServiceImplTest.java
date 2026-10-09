package com.terminal.monitor.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.terminal.monitor.config.MonitorProperties;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IpLocationServiceImplTest {

    /**
     * 验证本机地址和内网地址不调用公网服务即可返回明确归属地。
     */
    @Test
    void shouldResolveLocalAndPrivateAddress() {
        IpLocationServiceImpl service = new IpLocationServiceImpl(new MonitorProperties(), new ObjectMapper());

        assertEquals("本地", service.resolve("127.0.0.1"));
        assertEquals("内网", service.resolve("192.168.1.10"));
    }

    /**
     * 验证公网归属地响应能够解析，并且同一 IP 会复用缓存结果。
     */
    @Test
    void shouldResolvePublicAddressAndCacheResult() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/json/8.8.8.8", exchange -> {
            requestCount.incrementAndGet();
            byte[] response = "{\"status\":\"success\",\"country\":\"中国\",\"regionName\":\"浙江省\",\"city\":\"杭州\"}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            try (var outputStream = exchange.getResponseBody()) {
                outputStream.write(response);
            }
        });
        server.start();
        try {
            MonitorProperties properties = new MonitorProperties();
            properties.getIpLocation().setEndpoint("http://127.0.0.1:" + server.getAddress().getPort()
                    + "/json/{ip}?lang=zh-CN");
            IpLocationServiceImpl service = new IpLocationServiceImpl(properties, new ObjectMapper());

            assertEquals("中国 / 浙江省 / 杭州", service.resolve("8.8.8.8"));
            assertEquals("中国 / 浙江省 / 杭州", service.resolve("8.8.8.8"));
            assertEquals(1, requestCount.get());
        } finally {
            server.stop(0);
        }
    }

    /**
     * 验证主归属地服务不可用时能够切换备用服务继续解析。
     */
    @Test
    void shouldFallbackWhenPrimaryLocationServiceFails() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/primary/8.8.8.8", exchange -> {
            requestCount.incrementAndGet();
            exchange.sendResponseHeaders(503, -1);
            exchange.close();
        });
        server.createContext("/fallback/8.8.8.8", exchange -> {
            requestCount.incrementAndGet();
            byte[] response = "{\"status\":\"success\",\"country\":\"中国\",\"regionName\":\"浙江省\",\"city\":\"杭州\"}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            try (var outputStream = exchange.getResponseBody()) {
                outputStream.write(response);
            }
        });
        server.start();
        try {
            MonitorProperties properties = new MonitorProperties();
            String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
            properties.getIpLocation().setEndpoint(baseUrl + "/primary/{ip}");
            properties.getIpLocation().setFallbackEndpoint(baseUrl + "/fallback/{ip}");
            IpLocationServiceImpl service = new IpLocationServiceImpl(properties, new ObjectMapper());

            assertEquals("中国 / 浙江省 / 杭州", service.resolve("8.8.8.8"));
            assertEquals(2, requestCount.get());
        } finally {
            server.stop(0);
        }
    }

    /**
     * 验证英文归属地不会入库，并改用备用服务的中文结果。
     */
    @Test
    void shouldFallbackWhenPrimaryLocationIsEnglish() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/primary/8.8.8.8", exchange -> {
            byte[] response = "{\"success\":true,\"country\":\"United States\",\"region\":\"California\"}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, response.length);
            try (var outputStream = exchange.getResponseBody()) {
                outputStream.write(response);
            }
        });
        server.createContext("/fallback/8.8.8.8", exchange -> {
            byte[] response = "{\"success\":true,\"country\":\"美国\",\"region\":\"加利福尼亚州\"}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, response.length);
            try (var outputStream = exchange.getResponseBody()) {
                outputStream.write(response);
            }
        });
        server.start();
        try {
            MonitorProperties properties = new MonitorProperties();
            String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
            properties.getIpLocation().setEndpoint(baseUrl + "/primary/{ip}");
            properties.getIpLocation().setFallbackEndpoint(baseUrl + "/fallback/{ip}");

            assertEquals("美国 / 加利福尼亚州",
                    new IpLocationServiceImpl(properties, new ObjectMapper()).resolve("8.8.8.8"));
        } finally {
            server.stop(0);
        }
    }

    /**
     * 验证临时解析失败不会被按长期成功结果缓存，服务恢复后能够重新解析。
     */
    @Test
    void shouldRetryAfterUnknownLocationWithoutCachingFailure() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/json/8.8.8.8", exchange -> {
            int requestNumber = requestCount.incrementAndGet();
            byte[] response = requestNumber == 1
                    ? "{\"status\":\"fail\"}".getBytes(StandardCharsets.UTF_8)
                    : "{\"status\":\"success\",\"country\":\"中国\",\"regionName\":\"浙江省\",\"city\":\"杭州\"}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            try (var outputStream = exchange.getResponseBody()) {
                outputStream.write(response);
            }
        });
        server.start();
        try {
            MonitorProperties properties = new MonitorProperties();
            String endpoint = "http://127.0.0.1:" + server.getAddress().getPort() + "/json/{ip}";
            properties.getIpLocation().setEndpoint(endpoint);
            properties.getIpLocation().setFallbackEndpoint(endpoint);
            IpLocationServiceImpl service = new IpLocationServiceImpl(properties, new ObjectMapper());

            assertEquals("未知", service.resolve("8.8.8.8"));
            assertEquals("中国 / 浙江省 / 杭州", service.resolve("8.8.8.8"));
            assertEquals(2, requestCount.get());
        } finally {
            server.stop(0);
        }
    }

    /**
     * 验证非法客户端地址不会拼接到外部归属地查询地址。
     */
    @Test
    void shouldReturnUnknownForInvalidAddress() {
        IpLocationServiceImpl service = new IpLocationServiceImpl(new MonitorProperties(), new ObjectMapper());

        assertEquals("未知", service.resolve("unknown"));
    }
}
