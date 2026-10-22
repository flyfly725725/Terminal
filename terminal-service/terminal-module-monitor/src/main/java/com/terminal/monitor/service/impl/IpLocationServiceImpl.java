package com.terminal.monitor.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.terminal.common.utils.IpUtil;
import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.service.IpLocationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class IpLocationServiceImpl implements IpLocationService {

    private static final String UNKNOWN = "未知";
    private static final String CHINESE_ENDPOINT = "https://ipwho.is/{ip}?lang=zh-CN";

    private final MonitorProperties properties;
    private final ObjectMapper objectMapper;
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public IpLocationServiceImpl(MonitorProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    /**
     * 先处理本机和内网地址，再查询公网 IP 归属地并缓存解析结果。
     *
     * @param ipAddress IP地址
     * @return IP归属地展示文本
     */
    @Override
    public String resolve(String ipAddress) {
        String normalizedIp = normalizeIp(ipAddress);
        if (normalizedIp == null) {
            return UNKNOWN;
        }
        try {
            InetAddress address = InetAddress.getByName(normalizedIp);
            if (address.isLoopbackAddress()) {
                return "本地";
            }
            if (address.isSiteLocalAddress() || address.isLinkLocalAddress()) {
                return "内网";
            }
        } catch (Exception ignored) {
            return UNKNOWN;
        }
        if (!properties.getIpLocation().isEnabled()) {
            return UNKNOWN;
        }

        CacheEntry cached = cache.get(normalizedIp);
        if (cached != null && cached.expiresAt > System.currentTimeMillis()
                && !UNKNOWN.equals(cached.location)) {
            return cached.location;
        }
        if (cached != null) {
            cache.remove(normalizedIp, cached);
        }

        MonitorProperties.IpLocation locationProperties = properties.getIpLocation();
        String location = queryRemote(locationProperties.getEndpoint(), normalizedIp);
        boolean englishResult = location == null;
        String fallbackEndpoint = locationProperties.getFallbackEndpoint();
        if ((location == null || UNKNOWN.equals(location)) && fallbackEndpoint != null && !fallbackEndpoint.isBlank()
                && !fallbackEndpoint.equals(locationProperties.getEndpoint())) {
            location = queryRemote(fallbackEndpoint, normalizedIp);
            englishResult |= location == null;
        }
        if (englishResult && (location == null || UNKNOWN.equals(location))
                && !CHINESE_ENDPOINT.equals(locationProperties.getEndpoint())
                && !CHINESE_ENDPOINT.equals(fallbackEndpoint)) {
            location = queryRemote(CHINESE_ENDPOINT, normalizedIp);
        }
        if (location == null) {
            location = UNKNOWN;
        }
        if (!UNKNOWN.equals(location)) {
            putCache(normalizedIp, location);
        }
        return location;
    }

    /**
     * 校验并规范化客户端 IP，避免将非 IP 文本拼接到外部查询地址。
     *
     * @param ipAddress IP地址
     * @return 规范化后的IP地址，无效时为空
     */
    private String normalizeIp(String ipAddress) {
        if (ipAddress == null || ipAddress.isBlank()) {
            return null;
        }
        String normalizedIp = ipAddress.trim();
        if (normalizedIp.startsWith("[") && normalizedIp.endsWith("]")) {
            normalizedIp = normalizedIp.substring(1, normalizedIp.length() - 1);
        }
        return IpUtil.isValidIp(normalizedIp) ? normalizedIp : null;
    }

    /**
     * 调用指定的归属地服务并将国家、省份和城市拼接为展示文本。
     *
     * @param endpoint 归属地查询服务地址
     * @param ipAddress IP地址
     * @return 外部服务返回的归属地文本
     */
    private String queryRemote(String endpoint, String ipAddress) {
        MonitorProperties.IpLocation locationProperties = properties.getIpLocation();
        if (endpoint == null || endpoint.isBlank() || !endpoint.contains("{ip}")) {
            return UNKNOWN;
        }

        HttpURLConnection connection = null;
        try {
            String targetUrl = endpoint.replace("{ip}", ipAddress);
            connection = (HttpURLConnection) URI.create(targetUrl).toURL().openConnection();
            connection.setConnectTimeout(Math.max(100, locationProperties.getConnectTimeoutMs()));
            connection.setReadTimeout(Math.max(100, locationProperties.getReadTimeoutMs()));
            connection.setInstanceFollowRedirects(true);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9");
            connection.setRequestProperty("User-Agent", "terminal-monitor/1.0");
            int statusCode = connection.getResponseCode();
            if (statusCode < 200 || statusCode >= 300) {
                return UNKNOWN;
            }
            try (InputStream inputStream = connection.getInputStream()) {
                return parseLocation(objectMapper.readTree(inputStream));
            }
        } catch (Exception exception) {
            log.debug("IP 归属地解析失败，使用未知结果", exception);
            return UNKNOWN;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * 兼容不同归属地服务的字段命名并生成统一展示文本。
     *
     * @param root JSON根节点
     * @return 拼接后的国家、省份和城市信息
     */
    private String parseLocation(JsonNode root) {
        if (root == null || "fail".equalsIgnoreCase(root.path("status").asText())
                || (root.has("success") && !root.path("success").asBoolean())) {
            return UNKNOWN;
        }
        String country = firstText(root, "country_name", "country");
        String region = firstText(root, "regionName", "region");
        String city = firstText(root, "city");
        if (Stream.of(country, region, city).anyMatch(this::containsLatinText)) {
            return null;
        }
        String location = Stream.of(country, region, city).filter(value -> value != null && !value.isBlank())
                .distinct().collect(Collectors.joining(" / "));
        return location.isBlank() ? UNKNOWN : location;
    }

    /**
     * 拒绝在线服务返回的英文地名，避免中英文归属地混用。
     *
     * @param value 待处理值
     * @return 文本是否包含英文字母
     */
    private boolean containsLatinText(String value) {
        return value != null && value.codePoints().anyMatch(codePoint ->
                Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.LATIN);
    }

    /**
     * 从多个候选字段中读取第一个非空文本值。
     *
     * @param root JSON根节点
     * @param fieldNames 候选字段名称
     * @return 候选字段中首个非空文本值
     */
    private String firstText(JsonNode root, String... fieldNames) {
        for (String fieldName : fieldNames) {
            String value = root.path(fieldName).asText();
            if (!value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    /**
     * 按配置缓存归属地结果，避免高频访问重复请求外部服务。
     *
     * @param ipAddress IP地址
     * @param location IP归属地文本
     */
    private void putCache(String ipAddress, String location) {
        int maxEntries = Math.max(1, properties.getIpLocation().getCacheMaxEntries());
        if (cache.size() >= maxEntries && !cache.containsKey(ipAddress)) {
            cache.clear();
        }
        long ttlMillis = Math.max(1, properties.getIpLocation().getCacheTtlSeconds()) * 1000L;
        cache.put(ipAddress, new CacheEntry(location, System.currentTimeMillis() + ttlMillis));
    }

    private static class CacheEntry {
        private final String location;
        private final long expiresAt;

        private CacheEntry(String location, long expiresAt) {
            this.location = location;
            this.expiresAt = expiresAt;
        }
    }
}
