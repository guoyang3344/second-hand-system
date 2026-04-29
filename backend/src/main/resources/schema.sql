CREATE DATABASE IF NOT EXISTS `example_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `example_db`;

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(100) NOT NULL,
    `email` VARCHAR(100),
    `phone` VARCHAR(20),
    `role` INT DEFAULT 0 COMMENT '0-普通用户, 1-管理员',
    `create_time` DATETIME NOT NULL,
    `update_time` DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `product` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `description` TEXT,
    `price` DECIMAL(10,2) NOT NULL,
    `image_url` VARCHAR(255),
    `status` INT DEFAULT 1 COMMENT '0-下架, 1-上架, 2-已售出',
    `seller_id` BIGINT,
    `create_time` DATETIME NOT NULL,
    `update_time` DATETIME NOT NULL,
    FOREIGN KEY (`seller_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `orders` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `price` DECIMAL(10,2) NOT NULL,
    `status` INT DEFAULT 0 COMMENT '0-待支付, 1-已支付, 2-已完成',
    `create_time` DATETIME NOT NULL,
    `update_time` DATETIME NOT NULL,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `user` (`username`, `password`, `email`, `phone`, `role`, `create_time`, `update_time`) VALUES
('admin', 'admin123', 'admin@example.com', '13800138000', 1, NOW(), NOW()),
('user1', 'user123', 'user1@example.com', '13800138001', 0, NOW(), NOW());