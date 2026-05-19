-- =====================================================
-- 校园二手交易市场 — 样例商品数据
-- 使用前请确认：
-- 1. 找一个 role=1 且 status=1 的商家用户
-- 2. 将其 id 替换下面 seller_id 的值
-- =====================================================

-- 先查看可用商家账号
SELECT id, username, nickname, role, status FROM users WHERE role = 1 AND status = 1;

-- 将下面所有 1 替换为上面查到的商家 user id
SET @seller = 5;
SET @seller_name = '小明二手店';

-- 商品 1：高等数学教材
INSERT INTO products (seller_id, title, description, price, original_price, category, images, condition_level, quality, size, usage_instructions, negotiable, stock, status, view_count)
VALUES (@seller, '高等数学（第七版）上册 九成新', '同济大学出版，考研必备。仅前两章有少许笔记，其余全新。附课后习题答案。', 25.00, 49.80, '教材书籍', '/placeholder.jpg', '九成新', 9, 'A4', '考研复习用书，因已上岸故出售。知识点笔记清晰，适合备考。', 1, 1, 1, 0);

-- 商品 2：MacBook Pro 2022
INSERT INTO products (seller_id, title, description, price, original_price, category, images, condition_level, quality, size, usage_instructions, negotiable, stock, status, view_count)
VALUES (@seller, 'MacBook Pro 2022 M2 8GB 256GB 银色', '2023年3月购入，使用一年，无磕碰无划痕。电池循环98次，健康度95%。配件齐全含原装充电器和包装盒。', 5800.00, 9999.00, '电子产品', '/placeholder.jpg', '九五成新', 8, '13.3寸', '日常办公、编程使用，从未玩游戏。因升级M3故出售。', 1, 1, 1, 0);

-- 商品 3：网易严选人体工学椅
INSERT INTO products (seller_id, title, description, price, original_price, category, images, condition_level, quality, size, usage_instructions, negotiable, stock, status, view_count)
VALUES (@seller, '网易严选 人体工学椅 全网面 可躺', '使用半年，搬家急出。腰部支撑好，网面透气适合夏天。扶手3D可调，头枕可升降。', 380.00, 799.00, '生活用品', '/placeholder.jpg', '八成新', 7, '标准', '适合160-180cm身高使用。承重120kg。', 0, 1, 1, 0);

-- 商品 4：华为蓝牙耳机 FreeBuds Pro 3
INSERT INTO products (seller_id, title, description, price, original_price, category, images, condition_level, quality, size, usage_instructions, negotiable, stock, status, view_count)
VALUES (@seller, '华为 FreeBuds Pro 3 冰霜银 降噪耳机', '年会奖品，仅拆封试戴。全新未使用，包装配件齐全。主动降噪，Hi-Res音质。', 650.00, 1199.00, '电子产品', '/placeholder.jpg', '九九成新', 9, '均码', '支持华为/苹果/安卓手机通用。续航约30小时。', 1, 2, 1, 0);

-- 商品 5：宿舍用小冰箱
INSERT INTO products (seller_id, title, description, price, original_price, category, images, condition_level, quality, size, usage_instructions, negotiable, stock, status, view_count)
VALUES (@seller, '美的 迷你冰箱 42L 宿舍/租房专用', '毕业清仓，制冷效果完好。冷暖两用，噪音小，适合宿舍。送冰格一个。', 120.00, 349.00, '生活用品', '/placeholder.jpg', '七成新', 6, '42L', '功率仅50W，宿舍可用不跳闸。需要自取。', 1, 1, 1, 0);

-- 商品 6：尤尼克斯羽毛球拍
INSERT INTO products (seller_id, title, description, price, original_price, category, images, condition_level, quality, size, usage_instructions, negotiable, stock, status, view_count)
VALUES (@seller, '尤尼克斯 天斧100ZZ 羽毛球拍 4U', '体育课买的，用了一学期。拍框无裂，线拉26磅。握把胶带已换新。', 320.00, 680.00, '运动器材', '/placeholder.jpg', '八成新', 7, '4U/G5', '适合中级以上球友，进攻型拍。含原装拍套。', 0, 1, 1, 0);

-- 商品 7：秋冬羽绒服
INSERT INTO products (seller_id, title, description, price, original_price, category, images, condition_level, quality, size, usage_instructions, negotiable, stock, status, view_count)
VALUES (@seller, '优衣库 轻薄羽绒服 男款 黑色 L码', '穿过一个冬天，干洗过一次。保暖效果好，折叠可收纳成小袋。', 89.00, 299.00, '服装鞋帽', '/placeholder.jpg', '八成新', 7, 'L码（175/96A）', '适合170-180cm、65-75kg穿着。无异味，保存完好。', 1, 1, 1, 0);

-- 商品 8：二手吉他
INSERT INTO products (seller_id, title, description, price, original_price, category, images, condition_level, quality, size, usage_instructions, negotiable, stock, status, view_count)
VALUES (@seller, '雅马哈 F310 民谣吉他 41寸 入门款', '大一时买的，断断续续学了半年。琴弦已换Elixir，音色很好。送调音器、变调夹。', 350.00, 799.00, '其他', '/placeholder.jpg', '九成新', 8, '41寸', '非常适合初学者，按弦手感舒适。指板无变形。', 1, 1, 1, 0);

SELECT CONCAT('已插入 ', ROW_COUNT(), ' 件样例商品') AS result;
