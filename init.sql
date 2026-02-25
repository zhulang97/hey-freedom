-- 喂自由数据库初始化脚本

CREATE DATABASE IF NOT EXISTS heyfreedom DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE heyfreedom;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    openid VARCHAR(64) UNIQUE COMMENT '微信openid',
    nickname VARCHAR(64) COMMENT '昵称',
    avatar_url VARCHAR(255) COMMENT '头像URL',
    birthday DATE COMMENT '出生日期',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    retirement_age TINYINT DEFAULT 60 COMMENT '退休年龄',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_openid (openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 树洞帖子表
CREATE TABLE IF NOT EXISTS treehole_posts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '发布者ID',
    content TEXT COMMENT '文字内容',
    images JSON COMMENT '图片URL数组',
    mood VARCHAR(20) COMMENT '心情标签',
    is_public TINYINT DEFAULT 1 COMMENT '是否公开: 0-私密 1-公开',
    days_to_retirement INT COMMENT '发布时的倒计时天数',
    likes_count INT DEFAULT 0 COMMENT '点赞数',
    comments_count INT DEFAULT 0 COMMENT '评论数',
    audit_status TINYINT DEFAULT 0 COMMENT '审核状态: 0-待审核 1-通过 2-拒绝',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_is_public (is_public),
    INDEX idx_audit_status (audit_status),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='树洞帖子表';

-- 树洞点赞表
CREATE TABLE IF NOT EXISTS treehole_likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT COMMENT '帖子ID',
    user_id BIGINT COMMENT '用户ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_post_user (post_id, user_id),
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (post_id) REFERENCES treehole_posts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='树洞点赞表';

-- 树洞评论表
CREATE TABLE IF NOT EXISTS treehole_comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT COMMENT '帖子ID',
    user_id BIGINT COMMENT '用户ID',
    content VARCHAR(200) COMMENT '评论内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (post_id) REFERENCES treehole_posts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='树洞评论表';

-- 基金记录表
CREATE TABLE IF NOT EXISTS fund_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '用户ID',
    amount DECIMAL(12,2) COMMENT '存入金额',
    note VARCHAR(100) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='基金记录表';

-- 愿望清单表
CREATE TABLE IF NOT EXISTS wish_lists (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '用户ID',
    content VARCHAR(200) COMMENT '愿望内容',
    is_completed TINYINT DEFAULT 0 COMMENT '是否完成: 0-未完成 1-已完成',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_is_completed (is_completed),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='愿望清单表';

-- 插入测试数据
INSERT INTO users (openid, nickname, retirement_age) VALUES 
('test_openid_001', '打工人', 60);
