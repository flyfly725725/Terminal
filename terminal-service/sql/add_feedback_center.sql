CREATE TABLE IF NOT EXISTS `t_feedback`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '反馈 ID',
    `user_uuid`   VARCHAR(64)  NOT NULL COMMENT '提交人 UUID',
    `title`       VARCHAR(120) NOT NULL COMMENT '反馈标题',
    `content`     LONGTEXT     NOT NULL COMMENT 'Markdown 反馈内容',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '1待处理，2处理中，3已完成，4已关闭',
    `handle_by`   VARCHAR(64)           DEFAULT NULL COMMENT '最近处理人 UUID',
    `handle_time` DATETIME              DEFAULT NULL COMMENT '最近处理时间',
    `update_by`   VARCHAR(64)           DEFAULT NULL COMMENT '最近更新人 UUID',
    `create_time` DATETIME     NOT NULL COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL COMMENT '更新时间',
    `is_deleted`  TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_feedback_user_uuid` (`user_uuid`),
    KEY `idx_feedback_status` (`status`),
    KEY `idx_feedback_create_time` (`create_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '用户反馈';
