-- 创建数据库
CREATE DATABASE IF NOT EXISTS study_project
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE study_project;

-- 创建消息记录表
CREATE TABLE IF NOT EXISTS message_record (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    content     VARCHAR(500) NOT NULL COMMENT '消息内容',
    queue_name  VARCHAR(100) NOT NULL DEFAULT 'hello' COMMENT '队列名称',
    status      VARCHAR(20)  NOT NULL DEFAULT 'SUCCESS' COMMENT '发送状态：SUCCESS/FAIL',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    INDEX idx_create_time (create_time),
    INDEX idx_content (content(50))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RabbitMQ消息发送记录';