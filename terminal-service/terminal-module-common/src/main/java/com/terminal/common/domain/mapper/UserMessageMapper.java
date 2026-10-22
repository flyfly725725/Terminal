package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.terminal.common.domain.entity.UserMessageDO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 站内消息持久化。
 */
public interface UserMessageMapper extends BaseMapper<UserMessageDO> {
    /**
     * 按分类汇总当前接收人的未读消息，避免加载全部消息记录。
     *
     * @param receiver 接收人UUID
     * @return 按分类汇总当前接收人的未读消息集合
     */
    @Select("SELECT CASE WHEN message_type = 'ARTICLE_FAVORITE' THEN 'FAVORITE' "
            + "WHEN message_type = 'ARTICLE_LIKE' THEN 'LIKE' ELSE category END AS category, COUNT(*) AS total "
            + "FROM t_user_message WHERE receiver_uuid = #{receiver} AND is_deleted = 0 AND is_read = 0 "
            + "GROUP BY CASE WHEN message_type = 'ARTICLE_FAVORITE' THEN 'FAVORITE' "
            + "WHEN message_type = 'ARTICLE_LIKE' THEN 'LIKE' ELSE category END")
    List<Map<String, Object>> selectUnreadSummary(@Param("receiver") String receiver);
}
