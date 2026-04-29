-- 创建数据库
CREATE DATABASE IF NOT EXISTS second_hand_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE second_hand_system;

-- 创建用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role INT DEFAULT 0, -- 0: 普通用户, 1: 管理员
    status INT DEFAULT 1, -- 0: 禁用, 1: 启用
    create_time VARCHAR(50) NOT NULL,
    update_time VARCHAR(50) NOT NULL
);

-- 创建商品表
CREATE TABLE IF NOT EXISTS product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    image VARCHAR(255) NOT NULL,
    status INT DEFAULT 1, -- 0: 下架, 1: 上架
    user_id BIGINT NOT NULL,
    create_time VARCHAR(50) NOT NULL,
    update_time VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- 创建订单表
CREATE TABLE IF NOT EXISTS `order` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    status INT DEFAULT 0, -- 0: 待支付, 1: 已支付, 2: 已完成, 3: 已取消
    create_time VARCHAR(50) NOT NULL,
    update_time VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- 插入管理员账号
INSERT INTO user (username, password, email, phone, role, status, create_time, update_time)
VALUES ('admin', 'admin123', 'admin@example.com', '13800138000', 1, 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE password = 'admin123', email = 'admin@example.com', phone = '13800138000', role = 1, status = 1, update_time = NOW();
