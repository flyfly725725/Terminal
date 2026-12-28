package com.terminal.monitor.service;

import com.terminal.common.utils.PageResult;
import com.terminal.monitor.model.result.MonitorIpBlacklistResult;

import java.util.Collection;
import java.util.Set;

/**
 * 全站 IP 封禁服务。
 */
public interface MonitorIpBlacklistService {

    /**
     * 为指定 IP 新建或更新封禁。
     *
     * @param ipAddress 封禁 IP
     * @param durationMinutes 封禁分钟数
     * @param reason 封禁原因
     * @param operatorUuid 操作人 UUID
     * @param operatorName 操作人名称
     * @param currentRequestIp 当前请求 IP
     */
    void banIp(String ipAddress, Integer durationMinutes, String reason, String operatorUuid,
            String operatorName, String currentRequestIp);

    /**
     * 按记录 ID 或 IP 解除封禁。
     *
     * @param id 封禁记录 ID
     * @param ipAddress 解封 IP
     */
    void unbanIp(Long id, String ipAddress);

    /**
     * 分页查询封禁记录并刷新到期状态。
     *
     * @param ipAddress IP 地址搜索词
     * @param status 封禁状态
     * @param current 当前页码
     * @param size 每页条数
     * @return 黑名单分页结果
     */
    PageResult<MonitorIpBlacklistResult> findBlacklistPage(String ipAddress, Integer status, Long current, Long size);

    /**
     * 批量标记列表中仍被封禁的 IP。
     *
     * @param ipAddresses 待检查的 IP 地址
     * @return 已封禁的原始 IP 地址
     */
    Set<String> findBannedIps(Collection<String> ipAddresses);

    /**
     * 检查请求 IP 是否应被拦截。
     *
     * @param ipAddress 请求 IP
     * @return 是否处于封禁中
     */
    boolean isIpBanned(String ipAddress);

    /**
     * 应用启动时恢复有效封禁的缓存标记。
     */
    void warmupRedisBlacklist();
}
