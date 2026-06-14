CREATE DATABASE IF NOT EXISTS runtogether DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE runtogether;

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `openid` VARCHAR(64) NOT NULL UNIQUE,
    `nickname` VARCHAR(64) DEFAULT NULL,
    `avatar_url` VARCHAR(512) DEFAULT NULL,
    `created_at` DATETIME DEFAULT NOW(),
    `updated_at` DATETIME DEFAULT NOW() ON UPDATE NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `activity` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `creator_id` BIGINT NOT NULL,
    `title` VARCHAR(100) NOT NULL,
    `activity_date` DATE NOT NULL,
    `activity_time` TIME NOT NULL,
    `location_name` VARCHAR(200) NOT NULL,
    `latitude` DECIMAL(10,6) DEFAULT NULL,
    `longitude` DECIMAL(10,6) DEFAULT NULL,
    `signup_deadline` DATETIME NOT NULL,
    `max_participants` INT NOT NULL,
    `description` TEXT DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0报名中 1报名截止 2进行中 3已结束 4已取消',
    `created_at` DATETIME DEFAULT NOW(),
    `updated_at` DATETIME DEFAULT NOW() ON UPDATE NOW(),
    INDEX idx_creator_id (`creator_id`),
    INDEX idx_status (`status`),
    INDEX idx_activity_date (`activity_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `participant` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `activity_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `joined_at` DATETIME DEFAULT NOW(),
    UNIQUE INDEX uk_activity_user (`activity_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
