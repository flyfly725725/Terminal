package com.terminal.monitor.service.impl;

import com.terminal.common.domain.entity.MonitorHeartbeatDO;
import com.terminal.common.domain.mapper.MonitorHeartbeatMapper;
import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.service.MonitorHeartbeatService;
import org.springframework.stereotype.Service;

import javax.net.ssl.HttpsURLConnection;
import java.net.HttpURLConnection;
import java.net.URI;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class MonitorHeartbeatServiceImpl implements MonitorHeartbeatService {

    private final MonitorProperties properties;
    private final MonitorHeartbeatMapper heartbeatMapper;

    public MonitorHeartbeatServiceImpl(MonitorProperties properties, MonitorHeartbeatMapper heartbeatMapper) {
        this.properties = properties;
        this.heartbeatMapper = heartbeatMapper;
    }

    /**
     * 逐个检查有效配置目标并保存心跳结果。
     */
    @Override
    public void checkConfiguredTargets() {
        properties.getHeartbeatTargets().stream().filter(this::isValidTarget).forEach(this::checkTarget);
    }

    /**
     * 请求单个目标并记录状态码、耗时和失败原因。
     *
     * @param target 站点心跳检测目标
     */
    private void checkTarget(MonitorProperties.HeartbeatTarget target) {
        long startedAt = System.nanoTime();
        HttpURLConnection connection = null;
        Integer statusCode = null;
        LocalDateTime sslExpireTime = null;
        String errorMessage = null;
        boolean up = false;
        try {
            connection = (HttpURLConnection) URI.create(target.getUrl()).toURL().openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestMethod("GET");
            statusCode = connection.getResponseCode();
            up = statusCode >= 200 && statusCode < 400;
            if (connection instanceof HttpsURLConnection) {
                X509Certificate certificate = (X509Certificate) ((HttpsURLConnection) connection)
                        .getServerCertificates()[0];
                sslExpireTime = LocalDateTime.ofInstant(certificate.getNotAfter().toInstant(), ZoneId.systemDefault());
            }
        } catch (Exception e) {
            errorMessage = truncate(e.getMessage(), 1024);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
        int elapsed = (int) Math.min(Integer.MAX_VALUE, (System.nanoTime() - startedAt) / 1_000_000L);
        heartbeatMapper.insert(MonitorHeartbeatDO.builder().targetCode(target.getCode()).targetUrl(target.getUrl())
                .isUp(up).statusCode(statusCode).responseTimeMs(elapsed).sslExpireTime(sslExpireTime)
                .errorMessage(errorMessage).checkTime(LocalDateTime.now()).createTime(LocalDateTime.now()).build());
    }

    /**
     * 校验心跳目标编码和地址均已配置。
     *
     * @param target 站点心跳检测目标
     * @return 心跳目标是否已配置编码和地址
     */
    private boolean isValidTarget(MonitorProperties.HeartbeatTarget target) {
        if (target == null || target.getCode() == null || target.getUrl() == null) {
            return false;
        }
        try {
            String scheme = URI.create(target.getUrl()).getScheme();
            return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * 按数据库字段容量截断心跳错误信息。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 按字段容量截断后的心跳错误信息
     */
    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
