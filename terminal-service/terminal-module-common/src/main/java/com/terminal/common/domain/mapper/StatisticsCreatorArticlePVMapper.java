package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.terminal.common.domain.entity.StatisticsCreatorArticlePVDO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 创作者文章每日访问量 Mapper
 */
public interface StatisticsCreatorArticlePVMapper extends BaseMapper<StatisticsCreatorArticlePVDO> {

    /**
     * 在并发阅读事件中原子累加作者当天的文章访问量。
     *
     * @param authorId 作者UUID
     * @param date 统计日期
     * @return 受影响记录数
     */
    @Insert("INSERT INTO t_statistics_creator_article_pv " +
            "(author_id, pv_date, pv_count, create_time, update_time) " +
            "VALUES (#{authorId}, #{date}, 1, NOW(), NOW()) " +
            "ON DUPLICATE KEY UPDATE pv_count = pv_count + 1, update_time = NOW()")
    int increasePVCount(@Param("authorId") String authorId, @Param("date") LocalDate date);

    /**
     * 查询指定作者最近日期范围内的每日文章访问量。
     *
     * @param authorId 作者UUID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 创作者文章每日访问量记录列表
     */
    @Select("SELECT pv_date, pv_count FROM t_statistics_creator_article_pv " +
            "WHERE author_id = #{authorId} AND pv_date >= #{startDate} AND pv_date <= #{endDate} " +
            "ORDER BY pv_date")
    List<StatisticsCreatorArticlePVDO> selectDailyCounts(@Param("authorId") String authorId,
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
