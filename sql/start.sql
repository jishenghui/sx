use `fresh_market`;

-- 插入用户数据（管理员admin和普通用户user）
-- 密码使用MD5加密示例（实际生产环境建议使用更安全的加密方式）
INSERT INTO `user` (`username`, `password`, `role`)
VALUES
    ('admin', '$2a$10$WwmbYLPY410hKHtvDFWh8OFt7jEmhzR6T11hOQyHid6HZr1RnjI0C', 'admin'),  -- 管理员用户，密码admin123
    ('user', '$2a$10$WwmbYLPY410hKHtvDFWh8OFt7jEmhzR6T11hOQyHid6HZr1RnjI0C', 'user');     -- 普通用户，密码user123


-- 插入10个商品数据（生鲜商品）
INSERT INTO `product` (`product_name`, `price`, `stock`, `status`, `image_url`)
VALUES
    ('红富士苹果', 8.99, 50, 1, '/images/10001.jpg'),
    ('香蕉（海南）', 4.50, 30, 1, '/images/10002.jpg'),
    ('圣女果', 6.99, 40, 1, '/images/10003.jpg'),
    ('黄瓜', 3.80, 60, 1, '/images/10004.jpg'),
    ('西红柿', 5.20, 45, 1, '/images/10005.jpg'),
    ('草莓（盒装）', 15.99, 25, 1, '/images/10006.jpg'),
    ('赣南脐橙', 7.50, 35, 1, '/images/10007.jpg'),
    ('巨峰葡萄', 12.80, 20, 1, '/images/10008.jpg'),
    ('生菜', 4.20, 55, 1, '/images/10009.jpg'),
    ('西兰花', 6.50, 30, 1, '/images/10010.jpg');


-- 为普通用户（user，假设user_id=2）创建两个订单
-- 订单1：状态为"已支付"
INSERT INTO `order` (`user_id`, `total_amount`, `status`)
VALUES (2, 0, '已支付');  -- 先插入0，后续通过订单项计算更新

-- 订单1的订单项（关联商品1、2、3）
INSERT INTO `order_item` (`order_id`, `product_id`, `quantity`, `item_price`)
VALUES
    (1, 1, 2, 8.99),  -- 2斤红富士苹果，单价8.99
    (1, 2, 3, 4.50),  -- 3斤香蕉，单价4.50
    (1, 3, 1, 6.99);  -- 1斤圣女果，单价6.99

-- 更新订单1的总金额（8.99*2 + 4.50*3 + 6.99*1 = 17.98 + 13.5 + 6.99 = 38.47）
UPDATE `order`
SET `total_amount` = 38.47
WHERE `order_id` = 1;


-- 订单2：状态为"已完成"
INSERT INTO `order` (`user_id`, `total_amount`, `status`)
VALUES (2, 0, '已完成');  -- 先插入0，后续通过订单项计算更新

-- 订单2的订单项（关联商品5、6、8）
INSERT INTO `order_item` (`order_id`, `product_id`, `quantity`, `item_price`)
VALUES
    (2, 5, 2, 5.20),   -- 2斤西红柿，单价5.20
    (2, 6, 1, 15.99),  -- 1盒草莓，单价15.99
    (2, 8, 1, 12.80);  -- 1斤巨峰葡萄，单价12.80

-- 更新订单2的总金额（5.20*2 + 15.99*1 + 12.80*1 = 10.4 + 15.99 + 12.80 = 39.19）
UPDATE `order`
SET `total_amount` = 39.19
WHERE `order_id` = 2;


-- 为普通用户（user，user_id=2）创建购物车数据
INSERT INTO `cart` (`user_id`, `product_id`, `quantity`)
VALUES
    (2, 4, 2),   -- 2斤黄瓜
    (2, 7, 3),   -- 3斤赣南脐橙
    (2, 9, 1),   -- 1棵生菜
    (2, 10, 2);  -- 2棵西兰花


-- 插入第11-60个商品数据（生鲜商品）
INSERT INTO `product` (`product_name`, `price`, `stock`, `status`, `image_url`)
VALUES
-- 11-20
('芒果（海南）', 9.99, 40, 1, '/images/10011.jpg'),
('菠萝', 5.50, 35, 1, '/images/10012.jpg'),
('鸭梨', 6.80, 50, 1, '/images/10013.jpg'),
('猕猴桃', 7.99, 30, 1, '/images/10014.jpg'),
('柚子', 3.50, 25, 1, '/images/10015.jpg'),
('青椒', 4.20, 60, 1, '/images/10016.jpg'),
('茄子', 3.90, 55, 1, '/images/10017.jpg'),
('土豆', 2.80, 100, 1, '/images/10018.jpg'),
('胡萝卜', 3.20, 80, 1, '/images/10019.jpg'),
('洋葱', 2.50, 90, 1, '/images/10020.jpg'),

-- 21-30
('大蒜', 8.50, 40, 1, '/images/10021.jpg'),
('生姜', 7.20, 35, 1, '/images/10022.jpg'),
('芹菜', 4.50, 50, 1, '/images/10023.jpg'),
('菠菜', 5.80, 45, 1, '/images/10024.jpg'),
('油菜', 3.60, 60, 1, '/images/10025.jpg'),
('韭菜', 4.80, 50, 1, '/images/10026.jpg'),
('豆角', 7.50, 30, 1, '/images/10027.jpg'),
('苦瓜', 5.20, 40, 1, '/images/10028.jpg'),
('丝瓜', 6.30, 35, 1, '/images/10029.jpg'),
('冬瓜', 1.80, 70, 1, '/images/10030.jpg'),

-- 31-40
('南瓜', 2.20, 65, 1, '/images/10031.jpg'),
('西葫芦', 4.60, 45, 1, '/images/10032.jpg'),
('香菇', 12.80, 25, 1, '/images/10033.jpg'),
('金针菇', 6.50, 30, 1, '/images/10034.jpg'),
('杏鲍菇', 8.90, 35, 1, '/images/10035.jpg'),
('草莓（散装）', 13.99, 20, 1, '/images/10036.jpg'),
('蓝莓（盒装）', 19.99, 15, 1, '/images/10037.jpg'),
('车厘子（进口）', 39.99, 10, 1, '/images/10038.jpg'),
('火龙果（红心）', 10.99, 25, 1, '/images/10039.jpg'),
('火龙果（白心）', 8.99, 30, 1, '/images/10040.jpg'),

-- 41-50
('山竹', 25.99, 15, 1, '/images/10041.jpg'),
('榴莲', 29.99, 10, 1, '/images/10042.jpg'),
('荔枝', 12.50, 20, 1, '/images/10043.jpg'),
('龙眼', 9.80, 25, 1, '/images/10044.jpg'),
('枇杷', 15.80, 15, 1, '/images/10045.jpg'),
('杨梅', 18.99, 10, 1, '/images/10046.jpg'),
('樱桃', 29.99, 8, 1, '/images/10047.jpg'),
('葡萄柚', 6.50, 20, 1, '/images/10048.jpg'),
('柠檬', 5.99, 30, 1, '/images/10049.jpg'),
('圣女果（黄色）', 7.50, 35, 1, '/images/10050.jpg'),

-- 51-60
('小番茄', 6.80, 40, 1, '/images/10051.jpg'),
('黄瓜（水果型）', 4.50, 50, 1, '/images/10052.jpg'),
('西红柿（有机）', 7.20, 30, 1, '/images/10053.jpg'),
('生菜（罗马）', 5.50, 45, 1, '/images/10054.jpg'),
('油麦菜', 4.20, 55, 1, '/images/10055.jpg'),
('茼蒿', 6.80, 40, 1, '/images/10056.jpg'),
('香菜', 8.50, 30, 1, '/images/10057.jpg'),
('香葱', 5.20, 45, 1, '/images/10058.jpg'),
('芦笋', 15.80, 20, 1, '/images/10059.jpg'),
('秋葵', 9.90, 30, 1, '/images/10060.jpg');