package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.StatisticsArticlePVDO;

import java.time.LocalDate;
import java.util.List;

/**
 * ClassName: StatisticsArticlePVMapper
 * Package: com.terminal.weblog.common.domain.mapper
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-1 21:26
 * @Version 1.0
 */
public interface StatisticsArticlePVMapper extends BaseMapper<StatisticsArticlePVDO> {

    /**
     * 对指定日期的文章 PV 访问量进行 +1。
     *
     * @param date 统计日期
     * @return 受影响记录数
     */
    default int increasePVCount(LocalDate date) {
        return update(null, Wrappers.<StatisticsArticlePVDO>lambdaUpdate()
                .setSql("pv_count = pv_count + 1")
                .eq(StatisticsArticlePVDO::getPvDate, date));
    }

    /**
     * 查询最近一周的文章 PV 访问量记录。
     *
     * @return 最近一周的文章 PV 访问量记录集合
     */
    default List<StatisticsArticlePVDO> selectLatestWeekRecords() {
        return selectList(Wrappers.<StatisticsArticlePVDO>lambdaQuery()
                // 小于明天
                .le(StatisticsArticlePVDO::getPvDate, LocalDate.now().plusDays(1))
                .orderByDesc(StatisticsArticlePVDO::getPvDate)
                // 仅查询一周记录
                .last("limit 7"));
    }
}
