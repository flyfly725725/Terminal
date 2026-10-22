package com.terminal.monitor.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.MonitorErrorDO;
import com.terminal.common.domain.entity.MonitorHeartbeatDO;
import com.terminal.common.domain.entity.MonitorUserVisitLogDO;
import com.terminal.common.domain.entity.MonitorWebVitalDO;
import com.terminal.common.domain.mapper.MonitorErrorMapper;
import com.terminal.common.domain.mapper.MonitorHeartbeatMapper;
import com.terminal.common.domain.mapper.MonitorUserVisitLogMapper;
import com.terminal.common.domain.mapper.MonitorWebVitalMapper;
import com.terminal.monitor.service.MonitorRetentionBatchService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class MonitorRetentionBatchServiceImpl implements MonitorRetentionBatchService {

    private final MonitorUserVisitLogMapper visitMapper;
    private final MonitorWebVitalMapper vitalMapper;
    private final MonitorErrorMapper errorMapper;
    private final MonitorHeartbeatMapper heartbeatMapper;

    public MonitorRetentionBatchServiceImpl(MonitorUserVisitLogMapper visitMapper, MonitorWebVitalMapper vitalMapper,
                                            MonitorErrorMapper errorMapper, MonitorHeartbeatMapper heartbeatMapper) {
        this.visitMapper = visitMapper;
        this.vitalMapper = vitalMapper;
        this.errorMapper = errorMapper;
        this.heartbeatMapper = heartbeatMapper;
    }

    /**
     * 按主键子查询分批删除过期访问日志。
     *
     * @param cutoff 过期截止时间
     * @param batchSize 批次数量
     * @return 本批次删除的记录数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteVisitBatch(LocalDateTime cutoff, int batchSize) {
        return visitMapper.delete(Wrappers.<MonitorUserVisitLogDO>lambdaQuery()
                .lt(MonitorUserVisitLogDO::getReportTime, cutoff).last("LIMIT " + batchSize));
    }

    /**
     * 按主键子查询分批删除过期性能数据。
     *
     * @param cutoff 过期截止时间
     * @param batchSize 批次数量
     * @return 本批次删除的记录数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteVitalBatch(LocalDateTime cutoff, int batchSize) {
        return vitalMapper.delete(Wrappers.<MonitorWebVitalDO>lambdaQuery()
                .lt(MonitorWebVitalDO::getReportTime, cutoff).last("LIMIT " + batchSize));
    }

    /**
     * 按主键子查询分批删除过期错误日志。
     *
     * @param cutoff 过期截止时间
     * @param batchSize 批次数量
     * @return 本批次删除的记录数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteErrorBatch(LocalDateTime cutoff, int batchSize) {
        return errorMapper.delete(Wrappers.<MonitorErrorDO>lambdaQuery()
                .lt(MonitorErrorDO::getReportTime, cutoff).last("LIMIT " + batchSize));
    }

    /**
     * 按主键子查询分批删除过期心跳记录。
     *
     * @param cutoff 过期截止时间
     * @param batchSize 批次数量
     * @return 本批次删除的记录数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteHeartbeatBatch(LocalDateTime cutoff, int batchSize) {
        return heartbeatMapper.delete(Wrappers.<MonitorHeartbeatDO>lambdaQuery()
                .lt(MonitorHeartbeatDO::getCheckTime, cutoff).last("LIMIT " + batchSize));
    }
}
