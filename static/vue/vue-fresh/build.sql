create database `fresh_market`;
use `fresh_market`;
-- 用户表（存储用户信息及权限）
CREATE TABLE `user`
(
    `user_id`  INT          NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
    `username` VARCHAR(50)  NOT NULL COMMENT '登录用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '加密后的密码',
    `role`     VARCHAR(10)  NOT NULL DEFAULT 'user' COMMENT '权限（user=普通用户，admin=管理员）',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`) -- 确保用户名唯一
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';


-- 商品表（存储生鲜商品信息）
CREATE TABLE `product`
(
    `product_id`   INT            NOT NULL AUTO_INCREMENT COMMENT '商品唯一标识',
    `product_name` VARCHAR(100)   NOT NULL COMMENT '商品名称',
    `price`        DECIMAL(10, 2) NOT NULL COMMENT '商品单价（元）',
    `stock`        INT            NOT NULL DEFAULT 0 COMMENT '库存数量',
    `status`       TINYINT        NOT NULL DEFAULT 0 COMMENT '状态（0=下架，1=上架）',
    PRIMARY KEY (`product_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='商品表';


-- 订单表（存储订单整体信息）
CREATE TABLE `order`
(
    `order_id`     INT            NOT NULL AUTO_INCREMENT COMMENT '订单唯一标识',
    `user_id`      INT            NOT NULL COMMENT '下单用户（关联用户表）',
    `total_amount` DECIMAL(10, 2) NOT NULL COMMENT '订单总金额（元）',
    `status`       VARCHAR(20)    NOT NULL DEFAULT '待支付' COMMENT '订单状态（待支付/已支付/已发货/已完成）',
    PRIMARY KEY (`order_id`),
    KEY `fk_order_user` (`user_id`),
    CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT -- 禁止删除有订单的用户
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='订单表';


-- 订单子项表（存储订单中具体商品明细）
CREATE TABLE `order_item`
(
    `item_id`    INT            NOT NULL AUTO_INCREMENT COMMENT '子项唯一标识',
    `order_id`   INT            NOT NULL COMMENT '所属订单（关联订单表）',
    `product_id` INT            NOT NULL COMMENT '商品（关联商品表）',
    `quantity`   INT            NOT NULL COMMENT '购买数量',
    `item_price` DECIMAL(10, 2) NOT NULL COMMENT '下单时的商品单价（元）',
    PRIMARY KEY (`item_id`),
    KEY `fk_item_order` (`order_id`),
    KEY `fk_item_product` (`product_id`),
    CONSTRAINT `fk_item_order` FOREIGN KEY (`order_id`) REFERENCES `order` (`order_id`) ON DELETE RESTRICT,        -- 禁止删除有子项的订单
    CONSTRAINT `fk_item_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`) ON DELETE RESTRICT -- 禁止删除已下单的商品
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='订单子项表';


-- 购物车表（存储用户待购买商品）
CREATE TABLE `cart`
(
    `cart_id`     INT      NOT NULL AUTO_INCREMENT COMMENT '购物车记录唯一标识',
    `user_id`     INT      NOT NULL COMMENT '所属用户（关联用户表）',
    `product_id`  INT      NOT NULL COMMENT '商品（关联商品表）',
    `quantity`    INT      NOT NULL DEFAULT 1 COMMENT '购买数量',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入购物车时间',
    PRIMARY KEY (`cart_id`),
    -- 确保同一用户对同一商品只有一条购物车记录（避免重复添加）
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    -- 外键关联（禁止删除有购物车记录的用户/商品，避免数据无效）
    KEY `fk_cart_user` (`user_id`),
    KEY `fk_cart_product` (`product_id`),
    CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_cart_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`) ON DELETE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='购物车表';