package com.terminal.monitor.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.constant.RedisKeyConstants;
import com.terminal.common.domain.entity.MonitorIpBlacklistDO;
import com.terminal.common.domain.mapper.MonitorIpBlacklistMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.IpUtil;
import com.terminal.common.utils.PageResult;
import com.terminal.monitor.model.result.MonitorIpBlacklistResult;
import com.terminal.monitor.service.IpLocationService;
import com.terminal.monitor.service.MonitorIpBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 维护 IP 封禁记录和全站拦截缓存。
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MonitorIpBlacklistServiceImpl implements MonitorIpBlacklistService {

    // 封禁记录状态
    private static final int UNBANNED = 0;
    private static final int ACTIVE = 1;
    private static final int EXPIRED = 2;

    // 手动封禁来源和 Redis 生效标记
    private static final String MANUAL = "MANUAL";
    private static final boolean BANNED_MARKER = true;

    // 持久化记录、归属地及拦截缓存
    private final MonitorIpBlacklistMapper blacklistMapper;
    private final IpLocationService ipLocationService;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 保存手动封禁，并立即写入拦截缓存。
     *
     * @param ipAddress 封禁 IP
     * @param durationMinutes 封禁分钟数
     * @param reason 封禁原因
     * @param operatorUuid 操作人 UUID
     * @param operatorName 操作人名称
     * @param currentRequestIp 当前请求 IP
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void banIp(String ipAddress, Integer durationMinutes, String reason, String operatorUuid,
            String operatorName, String currentRequestIp) {
        String ip = requireBanTarget(ipAddress);
        if (ip.equals(toBanKeyIp(currentRequestIp))) {
            throw new BizException(ResultCodeEnum.IP_BAN_SELF_NOT_ALLOWED);
        }

        String location = resolveLocation(ip);
        String cleanReason = trimToLength(reason, 255);
        MonitorIpBlacklistDO activeRecord = blacklistMapper.selectOne(Wrappers.<MonitorIpBlacklistDO>lambdaQuery()
                .eq(MonitorIpBlacklistDO::getIpAddress, ip)
                .eq(MonitorIpBlacklistDO::getStatus, ACTIVE)
                .orderByDesc(MonitorIpBlacklistDO::getId)
                .last("LIMIT 1 FOR UPDATE"));

        LocalDateTime now = LocalDateTime.now().withNano(0);
        boolean temporary = durationMinutes != null && durationMinutes > 0;
        LocalDateTime expireTime = temporary ? now.plusMinutes(durationMinutes) : null;
        if (activeRecord == null) {
            blacklistMapper.insert(MonitorIpBlacklistDO.builder().ipAddress(ip).location(location)
                    .reason(cleanReason).source(MANUAL).status(ACTIVE).expireTime(expireTime)
                    .operatorUuid(operatorUuid).operatorName(operatorName).createTime(now).updateTime(now).build());
        } else {
            blacklistMapper.update(null, Wrappers.<MonitorIpBlacklistDO>lambdaUpdate()
                    .eq(MonitorIpBlacklistDO::getId, activeRecord.getId())
                    .set(MonitorIpBlacklistDO::getLocation, location)
                    .set(MonitorIpBlacklistDO::getReason, cleanReason)
                    .set(MonitorIpBlacklistDO::getExpireTime, expireTime)
                    .set(MonitorIpBlacklistDO::getOperatorUuid, operatorUuid)
                    .set(MonitorIpBlacklistDO::getOperatorName, operatorName)
                    .set(MonitorIpBlacklistDO::getUpdateTime, now));
        }

        String key = RedisKeyConstants.buildIpBanKey(ip);
        if (temporary) {
            redisTemplate.opsForValue().set(key, BANNED_MARKER, durationMinutes, TimeUnit.MINUTES);
        } else {
            redisTemplate.opsForValue().set(key, BANNED_MARKER);
        }
    }

    /**
     * 解除当前封禁。按历史记录重试时保留随后创建的封禁。
     *
     * @param id 封禁记录 ID
     * @param ipAddress 解封 IP
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbanIp(Long id, String ipAddress) {
        String ip;
        if (id != null) {
            MonitorIpBlacklistDO record = blacklistMapper.selectById(id);
            if (record == null) {
                throw new BizException(ResultCodeEnum.IP_BLACKLIST_NOT_FOUND);
            }
            ip = record.getIpAddress();
        } else {
            if (ipAddress == null || ipAddress.isBlank()) {
                throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
            }
            ip = requireBanTarget(ipAddress);
        }

        int changed = blacklistMapper.update(null, Wrappers.<MonitorIpBlacklistDO>lambdaUpdate()
                .eq(id != null, MonitorIpBlacklistDO::getId, id)
                .eq(MonitorIpBlacklistDO::getIpAddress, ip)
                .eq(MonitorIpBlacklistDO::getStatus, ACTIVE)
                .set(MonitorIpBlacklistDO::getStatus, UNBANNED)
                .set(MonitorIpBlacklistDO::getUpdateTime, LocalDateTime.now()));
        if (id == null || changed > 0) {
            redisTemplate.delete(RedisKeyConstants.buildIpBanKey(ip));
        }
    }

    /**
     * 标记到期记录后，按 IP 和状态筛选封禁历史。
     *
     * @param ipAddress IP 地址搜索词
     * @param status 封禁状态
     * @param current 当前页码
     * @param size 每页条数
     * @return 黑名单分页结果
     */
    @Override
    public PageResult<MonitorIpBlacklistResult> findBlacklistPage(
            String ipAddress, Integer status, Long current, Long size) {
        expireRecords(LocalDateTime.now());
        long pageNumber = current == null ? 1 : Math.max(1, current);
        long pageSize = size == null ? 10 : Math.max(1, Math.min(100, size));
        String keyword = ipAddress == null ? "" : ipAddress.trim();
        String normalizedIp = keyword.contains(":") ? toBanKeyIp(keyword) : null;
        Page<MonitorIpBlacklistDO> page = blacklistMapper.selectPage(new Page<>(pageNumber, pageSize),
                Wrappers.<MonitorIpBlacklistDO>lambdaQuery()
                        .and(!keyword.isEmpty(), query -> query.like(MonitorIpBlacklistDO::getIpAddress, keyword)
                                .or(normalizedIp != null && !normalizedIp.equals(keyword),
                                        ipQuery -> ipQuery.eq(MonitorIpBlacklistDO::getIpAddress, normalizedIp)))
                        .eq(status != null, MonitorIpBlacklistDO::getStatus, status)
                        .orderByDesc(MonitorIpBlacklistDO::getCreateTime, MonitorIpBlacklistDO::getId));
        List<MonitorIpBlacklistResult> records = page.getRecords().stream()
                .map(this::toResult).collect(Collectors.toList());
        return PageResult.success(page, records);
    }

    /**
     * 批量读取封禁标记，缓存异常时查询数据库中的有效封禁。
     *
     * @param ipAddresses 待检查的 IP 地址
     * @return 已封禁的原始 IP 地址
     */
    @Override
    public Set<String> findBannedIps(Collection<String> ipAddresses) {
        if (ipAddresses == null || ipAddresses.isEmpty()) {
            return Set.of();
        }
        Map<String, String> normalizedIps = new HashMap<>();
        for (String ipAddress : ipAddresses) {
            String ip = toBanKeyIp(ipAddress);
            if (ip != null) {
                normalizedIps.put(ipAddress, ip);
            }
        }
        if (normalizedIps.isEmpty()) {
            return Set.of();
        }

        List<String> ips = new ArrayList<>(new HashSet<>(normalizedIps.values()));
        Set<String> bannedIps = new HashSet<>();
        try {
            List<String> keys = ips.stream().map(RedisKeyConstants::buildIpBanKey).collect(Collectors.toList());
            List<Object> values = redisTemplate.opsForValue().multiGet(keys);
            if (values == null || values.size() != ips.size()) {
                throw new IllegalStateException("IP 封禁缓存返回数量不匹配");
            }
            for (int i = 0; i < ips.size(); i++) {
                if (values.get(i) != null) {
                    bannedIps.add(ips.get(i));
                }
            }
        } catch (RuntimeException e) {
            log.warn("批量读取 IP 封禁缓存失败，改查数据库，IP 数量={}", ips.size(), e);
            LocalDateTime now = LocalDateTime.now();
            blacklistMapper.selectList(Wrappers.<MonitorIpBlacklistDO>lambdaQuery()
                    .select(MonitorIpBlacklistDO::getIpAddress)
                    .in(MonitorIpBlacklistDO::getIpAddress, ips)
                    .eq(MonitorIpBlacklistDO::getStatus, ACTIVE)
                    .and(query -> query.isNull(MonitorIpBlacklistDO::getExpireTime)
                            .or().gt(MonitorIpBlacklistDO::getExpireTime, now)))
                    .forEach(record -> bannedIps.add(record.getIpAddress()));
        }

        return normalizedIps.entrySet().stream()
                .filter(entry -> bannedIps.contains(entry.getValue()))
                .map(Map.Entry::getKey).collect(Collectors.toSet());
    }

    /**
     * 读取拦截标记，缓存异常时放行请求。
     *
     * @param ipAddress 请求 IP
     * @return 是否处于封禁中
     */
    @Override
    public boolean isIpBanned(String ipAddress) {
        String ip = toBanKeyIp(ipAddress);
        if (ip == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(RedisKeyConstants.buildIpBanKey(ip)));
        } catch (RuntimeException e) {
            log.warn("读取 IP 封禁缓存失败，放行请求，ip={}", ip, e);
            return false;
        }
    }

    /**
     * 恢复封禁标记，临时封禁按剩余秒数写入。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void warmupRedisBlacklist() {
        expireRecords(LocalDateTime.now());
        List<MonitorIpBlacklistDO> records = blacklistMapper.selectList(Wrappers.<MonitorIpBlacklistDO>lambdaQuery()
                .select(MonitorIpBlacklistDO::getIpAddress, MonitorIpBlacklistDO::getExpireTime)
                .eq(MonitorIpBlacklistDO::getStatus, ACTIVE)
                .last("FOR UPDATE"));
        for (MonitorIpBlacklistDO record : records) {
            String key = RedisKeyConstants.buildIpBanKey(record.getIpAddress());
            LocalDateTime expireTime = record.getExpireTime();
            if (expireTime == null) {
                redisTemplate.opsForValue().set(key, BANNED_MARKER);
            } else {
                long remainingMillis = Duration.between(LocalDateTime.now(), expireTime).toMillis();
                if (remainingMillis > 0) {
                    redisTemplate.opsForValue().set(key, BANNED_MARKER,
                            (remainingMillis + 999) / 1000, TimeUnit.SECONDS);
                }
            }
        }
    }

    /**
     * 批量记录已到期的封禁。
     *
     * @param now 当前时间
     */
    private void expireRecords(LocalDateTime now) {
        blacklistMapper.update(null, Wrappers.<MonitorIpBlacklistDO>lambdaUpdate()
                .eq(MonitorIpBlacklistDO::getStatus, ACTIVE)
                .le(MonitorIpBlacklistDO::getExpireTime, now)
                .set(MonitorIpBlacklistDO::getStatus, EXPIRED)
                .set(MonitorIpBlacklistDO::getUpdateTime, now));
    }

    /**
     * 校验可封禁目标并统一地址表示。
     *
     * @param ipAddress 封禁 IP
     * @return 规范化后的 IP
     */
    private String requireBanTarget(String ipAddress) {
        String ip = ipAddress == null ? "" : ipAddress.trim();
        if (IpUtil.UNKNOWN_IP.equals(ip) || "localhost".equalsIgnoreCase(ip)) {
            throw new BizException(ResultCodeEnum.IP_BAN_INVALID_TARGET);
        }
        if (!IpUtil.isValidIp(ip)) {
            throw new BizException(ResultCodeEnum.IP_ERROR_NOT_VALID);
        }
        String normalizedIp = normalizeIp(ip);
        if (normalizedIp == null) {
            throw new BizException(ResultCodeEnum.IP_BAN_INVALID_TARGET);
        }
        return normalizedIp;
    }

    /**
     * 忽略未知、无效及回环地址。
     *
     * @param ipAddress 待检查的 IP
     * @return 可检查的规范化 IP，忽略时为空
     */
    private String toBanKeyIp(String ipAddress) {
        String ip = ipAddress == null ? "" : ipAddress.trim();
        return IpUtil.isValidIp(ip) ? normalizeIp(ip) : null;
    }

    /**
     * 统一等价 IPv6 地址，并排除 IPv4 和 IPv6 回环地址。
     *
     * @param ip 已校验的 IP
     * @return 规范化 IP，回环地址返回空值
     */
    private String normalizeIp(String ip) {
        if (!ip.contains(":")) {
            return ip.startsWith("127.") ? null : ip;
        }
        try {
            int scopeIndex = ip.indexOf('%');
            InetAddress address = InetAddress.getByName(scopeIndex < 0 ? ip : ip.substring(0, scopeIndex));
            return address.isLoopbackAddress() ? null : address.getHostAddress();
        } catch (UnknownHostException e) {
            return null;
        }
    }

    /**
     * 解析封禁时的归属地，解析失败时保存为未知。
     *
     * @param ip 封禁 IP
     * @return 归属地文本
     */
    private String resolveLocation(String ip) {
        try {
            String location = trimToLength(ipLocationService.resolve(ip), 128);
            return location.isEmpty() ? IpUtil.UNKNOWN_IP : location;
        } catch (RuntimeException e) {
            log.warn("解析封禁 IP 归属地失败，ip={}", ip, e);
            return IpUtil.UNKNOWN_IP;
        }
    }

    /**
     * 清理文本并按数据库字段长度截断。
     *
     * @param value 原始文本
     * @param maxLength 最大字符数
     * @return 清理后的文本
     */
    private String trimToLength(String value, int maxLength) {
        String text = value == null ? "" : value.strip();
        int length = Math.min(text.codePointCount(0, text.length()), maxLength);
        return text.substring(0, text.offsetByCodePoints(0, length));
    }

    /**
     * 生成后台列表需要的封禁记录。
     *
     * @param record IP 封禁记录
     * @return IP 黑名单列表记录
     */
    private MonitorIpBlacklistResult toResult(MonitorIpBlacklistDO record) {
        return MonitorIpBlacklistResult.builder().id(record.getId()).ipAddress(record.getIpAddress())
                .location(record.getLocation()).reason(record.getReason()).source(record.getSource())
                .status(record.getStatus()).expireTime(record.getExpireTime()).operatorName(record.getOperatorName())
                .createTime(record.getCreateTime()).updateTime(record.getUpdateTime()).build();
    }
}
