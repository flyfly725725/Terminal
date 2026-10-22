package com.terminal.monitor.event.subscriber;

import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.monitor.event.MonitorBatchEvent;
import com.terminal.monitor.model.command.MonitorBatchCommand;
import com.terminal.monitor.model.command.MonitorEventCommand;
import com.terminal.monitor.service.MonitorBatchPersistService;
import com.terminal.monitor.service.MonitorPageResolver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
public class MonitorBatchSubscriber {

    private final MonitorBatchPersistService persistService;
    private final MonitorPageResolver pageResolver;
    private final SysUserMapper userMapper;

    public MonitorBatchSubscriber(MonitorBatchPersistService persistService, MonitorPageResolver pageResolver,
                                  SysUserMapper userMapper) {
        this.persistService = persistService;
        this.pageResolver = pageResolver;
        this.userMapper = userMapper;
    }

    /**
     * 按事件类型拆分监控批次，并分别触发访问、性能和错误数据持久化。
     *
     * @param batchEvent 监控事件批次
     */
    @Async("monitorTaskExecutor")
    @EventListener
    public void handle(MonitorBatchEvent batchEvent) {
        MonitorBatchCommand command = batchEvent.getCommand();
        Map<String, List<MonitorEventCommand>> grouped = command.getEvents().stream()
                .collect(Collectors.groupingBy(MonitorEventCommand::getType));
        persistVisits(batchEvent, command, grouped.getOrDefault("PAGE_VIEW", Collections.emptyList()));
        persistVitals(batchEvent, command, grouped.getOrDefault("WEB_VITAL", Collections.emptyList()));
        persistErrors(batchEvent, command, grouped.getOrDefault("ERROR", Collections.emptyList()));
    }

    /**
     * 补充页面标题和用户快照后写入访问事件，单类事件失败不影响其他类型。
     *
     * @param batchEvent 监控事件批次
     * @param command 监控批次采集命令
     * @param events 监控事件采集命令列表
     */
    private void persistVisits(MonitorBatchEvent batchEvent, MonitorBatchCommand command,
                               List<MonitorEventCommand> events) {
        if (events.isEmpty()) {
            return;
        }
        try {
            Map<String, String> titles = pageResolver.resolveTitles(events);
            Map<String, String> nickNames = findNickNames(command.getContext().getUserUuid());
            persistService.persistVisits(command, events, titles, nickNames);
        } catch (Exception e) {
            log.error("写入页面访问监控失败, batchId: {}, eventIds: {}", batchEvent.getBatchId(), eventIds(events), e);
        }
    }

    /**
     * 写入 Web Vitals 事件并记录失败批次上下文。
     *
     * @param batchEvent 监控事件批次
     * @param command 监控批次采集命令
     * @param events 监控事件采集命令列表
     */
    private void persistVitals(MonitorBatchEvent batchEvent, MonitorBatchCommand command,
                               List<MonitorEventCommand> events) {
        if (events.isEmpty()) {
            return;
        }
        try {
            persistService.persistVitals(command, events);
        } catch (Exception e) {
            log.error("写入性能监控失败, batchId: {}, eventIds: {}", batchEvent.getBatchId(), eventIds(events), e);
        }
    }

    /**
     * 写入前端错误事件并记录失败批次上下文。
     *
     * @param batchEvent 监控事件批次
     * @param command 监控批次采集命令
     * @param events 监控事件采集命令列表
     */
    private void persistErrors(MonitorBatchEvent batchEvent, MonitorBatchCommand command,
                               List<MonitorEventCommand> events) {
        if (events.isEmpty()) {
            return;
        }
        try {
            persistService.persistErrors(command, events);
        } catch (Exception e) {
            log.error("写入错误监控失败, batchId: {}, eventIds: {}", batchEvent.getBatchId(), eventIds(events), e);
        }
    }

    /**
     * 查询当前登录用户昵称，作为访问日志的历史快照。
     *
     * @param userUuid 用户UUID
     * @return 当前登录用户昵称映射
     */
    private Map<String, String> findNickNames(String userUuid) {
        if (userUuid == null || userUuid.isBlank()) {
            return Collections.emptyMap();
        }
        return userMapper.selectBatchIds(Collections.singleton(userUuid)).stream()
                .collect(Collectors.toMap(SysUserDO::getUuid, SysUserDO::getNickName, (left, right) -> left));
    }

    /**
     * 提取事件标识，用于异步写入失败日志定位原始事件。
     *
     * @param events 监控事件采集命令列表
     * @return 提取事件标识集合
     */
    private List<String> eventIds(List<MonitorEventCommand> events) {
        return events.stream().map(MonitorEventCommand::getEventId).collect(Collectors.toList());
    }
}
