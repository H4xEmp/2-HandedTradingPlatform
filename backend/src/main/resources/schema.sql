-- 创建数据库
CREATE DATABASE IF NOT EXISTS `2023011279` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `2023011279`;

-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    phone VARCHAR(20),
    email VARCHAR(100),
    role TINYINT NOT NULL DEFAULT 0 COMMENT '0-普通用户 1-商家 2-管理员',
    status TINYINT NOT NULL DEFAULT 2 COMMENT '0-禁用 1-正常 2-待审核',
    name VARCHAR(50) COMMENT '真实姓名',
    city VARCHAR(50),
    gender TINYINT DEFAULT 0 COMMENT '0-未知 1-男 2-女',
    bank_account CHAR(16) COMMENT '银行账号',
    student_id VARCHAR(30) COMMENT '学号',
    school VARCHAR(100),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '用户表';

-- 商家等级表
CREATE TABLE merchant_levels (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    level_name VARCHAR(50) NOT NULL COMMENT '等级名称',
    min_score INT NOT NULL DEFAULT 0 COMMENT '最低积分门槛',
    discount DECIMAL(3,2) NOT NULL DEFAULT 1.00,
    fee_rate DECIMAL(6,4) NOT NULL DEFAULT 0.0010 COMMENT '平台手续费率',
    badge VARCHAR(255) COMMENT '等级徽章图标',
    description VARCHAR(255),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '商家等级表';

-- 商家信息表
CREATE TABLE merchants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    level_id BIGINT NOT NULL DEFAULT 1,
    total_sales INT NOT NULL DEFAULT 0 COMMENT '累计销量',
    rating DECIMAL(2,1) NOT NULL DEFAULT 5.0 COMMENT '综合评分',
    real_name VARCHAR(50),
    gender TINYINT COMMENT '1-男 2-女',
    phone VARCHAR(20),
    bank_account CHAR(16),
    business_license VARCHAR(255) COMMENT '营业执照图片',
    id_card_image VARCHAR(255) COMMENT '身份证图片',
    audit_status TINYINT NOT NULL DEFAULT 0 COMMENT '0-待审核 1-已通过 2-已拒绝',
    audit_remark VARCHAR(255),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (level_id) REFERENCES merchant_levels(id)
) COMMENT '商家信息表';

-- 商品表
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    seller_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2) COMMENT '原价',
    category VARCHAR(50) NOT NULL COMMENT '分类',
    images VARCHAR(1000) COMMENT '图片URL，逗号分隔',
    quality TINYINT NOT NULL DEFAULT 9 COMMENT '成色 1-10（兼容旧数据）',
    condition_level VARCHAR(20) NOT NULL DEFAULT '九成新' COMMENT '全新/九成新/八成新/七成新/六成新及以下',
    size VARCHAR(50) COMMENT '尺寸规格',
    usage_instructions VARCHAR(500) COMMENT '使用说明',
    negotiable TINYINT NOT NULL DEFAULT 0 COMMENT '0-不议价 1-可议价',
    stock INT NOT NULL DEFAULT 1,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '0-下架 1-在售 2-已售罄',
    view_count INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES users(id)
) COMMENT '商品表';

-- 订单表
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单编号',
    buyer_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    total_amount DECIMAL(10,2) NOT NULL,
    platform_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '平台手续费',
    seller_income DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '卖家实际到账',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0-待付款 1-已付款 2-已发货 3-已完成 4-已取消 5-退款中',
    pay_time DATETIME,
    ship_time DATETIME,
    finish_time DATETIME,
    return_request_time DATETIME COMMENT '申请退货时间',
    auto_confirm_deadline DATETIME COMMENT '7天自动确认截止时间',
    remark VARCHAR(255),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (buyer_id) REFERENCES users(id),
    FOREIGN KEY (seller_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '订单表';

-- 钱包表
CREATE TABLE wallets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    frozen_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT '钱包表';

-- 钱包流水表
CREATE TABLE wallet_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    wallet_id BIGINT NOT NULL,
    type TINYINT NOT NULL COMMENT '1-充值 2-提现 3-支付 4-收入 5-退款',
    amount DECIMAL(10,2) NOT NULL,
    order_id BIGINT,
    description VARCHAR(255),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (wallet_id) REFERENCES wallets(id),
    FOREIGN KEY (order_id) REFERENCES orders(id)
) COMMENT '钱包流水表';

-- 积分表
CREATE TABLE points (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    balance INT NOT NULL DEFAULT 0 COMMENT '当前积分',
    total_earned INT NOT NULL DEFAULT 0 COMMENT '累计获得',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT '积分表';

-- 积分流水表
CREATE TABLE point_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type TINYINT NOT NULL COMMENT '1-购物奖励 2-签到 3-评价奖励 4-消费抵扣',
    points INT NOT NULL,
    description VARCHAR(255),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT '积分流水表';

-- 购物车表
CREATE TABLE cart_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_product (user_id, product_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '购物车表';

-- 评价表
CREATE TABLE reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL UNIQUE,
    reviewer_id BIGINT NOT NULL,
    target_id BIGINT NOT NULL COMMENT '被评价人',
    product_id BIGINT NOT NULL,
    rating TINYINT NOT NULL COMMENT '商品评分 1-5星',
    service_rating TINYINT COMMENT '商家服务态度评分 1-5星',
    content VARCHAR(500),
    images VARCHAR(1000),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (reviewer_id) REFERENCES users(id),
    FOREIGN KEY (target_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
) COMMENT '评价表';

-- 消息表
CREATE TABLE messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    product_id BIGINT,
    content VARCHAR(1000) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(id),
    FOREIGN KEY (receiver_id) REFERENCES users(id)
) COMMENT '聊天消息表';

-- 初始化商家等级数据（5级费率体系）
INSERT INTO merchant_levels (level_name, min_score, discount, fee_rate, description) VALUES
('1级', 0, 1.00, 0.0010, '手续费0.1%'),
('2级', 100, 1.00, 0.0020, '手续费0.2%'),
('3级', 300, 1.00, 0.0050, '手续费0.5%'),
('4级', 800, 1.00, 0.0075, '手续费0.75%'),
('5级', 2000, 1.00, 0.0100, '手续费1%');

-- 初始化管理员账号（密码: admin123，实际使用时应加密）
INSERT INTO users (username, password, nickname, role, status) VALUES
('admin', 'admin123', '系统管理员', 2, 1);
