CREATE TABLE IF NOT EXISTS zh_notification (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'id',
    userId BIGINT NOT NULL COMMENT '接收用户ID',
    title VARCHAR(256) NOT NULL COMMENT '通知标题',
    content TEXT COMMENT '通知内容',
    type INT NOT NULL DEFAULT 0 COMMENT '通知类型（0-系统通知，1-审核通知，2-点赞通知，3-评论通知）',
    isRead INT NOT NULL DEFAULT 0 COMMENT '是否已读（0-未读，1-已读）',
    relatedId BIGINT COMMENT '关联ID',
    relatedType VARCHAR(64) COMMENT '关联类型',
    createTime DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_userId (userId),
    INDEX idx_isRead (isRead),
    INDEX idx_createTime (createTime)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知';
