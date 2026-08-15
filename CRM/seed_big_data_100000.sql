-- ============================================================
-- CRM 大数据模拟脚本：5 张表各新增 100,000 条模拟数据
-- 目标库：simple_crm     字符集：utf8mb4
-- ------------------------------------------------------------
-- 生成内容（deleted_at = b'0'，全部为正常数据）：
--   users          100,000  （seed_big_user_000001 ~ _100000）
--   customers      100,000  （负责人 = 前 2000 名新用户，每人约 50 个客户）
--   contacts       100,000  （每个客户 1 个主联系人，手机号/邮箱唯一）
--   follow_ups     100,000  （每个客户 1 条跟进，sales_id = 客户负责人）
--   customer_tags  100,000  （每个客户 1 个标签）
--   总计 500,000 行
-- ------------------------------------------------------------
-- 使用方式：
--   mysql -uroot -p --default-character-set=utf8mb4 simple_crm -e "source CRM/seed_big_data_100000.sql"
-- ------------------------------------------------------------
-- 说明：
--   1) 采用"数字表 0..99999 + 批量 INSERT...SELECT"，无需逐条书写，插入极快。
--   2) 密码哈希对应明文 123456（与项目现有种子用户一致）。
--   3) 利用插入前 MAX(id) 快照做算术定位，子表按连续自增 id 精确挂接，
--      不误伤库中已有数据。
--   4) 想改数量：把数字表上限 9 改成 99（100 万）或 999（1000 万）即可
--      （同时同步调整用户名 LPAD 位数）。
--   5) 本脚本设计为"运行一次"。重复运行会因 uk_username 唯一约束报错，
--      如需重跑，请先执行文件末尾【清理块】。
-- ============================================================

SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 0. 数字表：n = 0 .. 99,999（5 个 0..9 笛卡尔积 = 10^5）
-- ------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS num_seq;
CREATE TEMPORARY TABLE num_seq (n INT PRIMARY KEY);

INSERT INTO num_seq
WITH RECURSIVE d(n) AS (
    SELECT 0 UNION ALL SELECT n + 1 FROM d WHERE n < 9
)
SELECT d1.n + d2.n * 10 + d3.n * 100 + d4.n * 1000 + d5.n * 10000
FROM d d1, d d2, d d3, d d4, d d5;

-- 记录插入前的自增水位，用于子表算术挂接
SET @u_max = (SELECT COALESCE(MAX(id), 0) FROM users);
SET @c_max = (SELECT COALESCE(MAX(id), 0) FROM customers);

START TRANSACTION;

-- ------------------------------------------------------------
-- 1. 用户 100,000 条
-- ------------------------------------------------------------
INSERT INTO users (username, password_hash, real_name, role, status, created_at, updated_at, deleted_at)
SELECT
    CONCAT('seed_big_user_', LPAD(1 + s.n, 6, '0')),
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa',
    CONCAT(
        ELT(1 + MOD(s.n, 10), '王','李','张','刘','陈','杨','赵','黄','周','吴'),
        ELT(1 + MOD(FLOOR(s.n / 10), 20), '伟','芳','娜','秀英','敏','静','丽','强','磊','军','洋','勇','艳','杰','娟','涛','明','超','秀兰','霞')
    ),
    ELT(1 + MOD(s.n, 5), 'sales','sales','sales','manager','admin'),
    1,
    DATE_SUB(NOW(), INTERVAL MOD(s.n, 365) DAY),
    NOW(),
    b'0'
FROM num_seq s;

-- ------------------------------------------------------------
-- 2. 客户 100,000 条；负责人 = 前 2000 名新用户（每人约 50 个客户）
-- ------------------------------------------------------------
INSERT INTO customers (name, industry, source, status, owner_id, address, created_at, updated_at, deleted_at)
SELECT
    CONCAT(
        ELT(1 + MOD(s.n, 10), '北京','上海','广州','深圳','杭州','南京','成都','武汉','西安','厦门'),
        ELT(1 + MOD(FLOOR(s.n / 10), 20), '华兴','宏图','瑞泽','联创','鼎盛','中科','天成','博远','金辉','恒信','嘉禾','卓越','信达','锐驰','星辰','合众','云顶','正和','东方','普天'),
        ELT(1 + MOD(FLOOR(s.n / 200), 10), '科技','数码','智能','网络','电子','软件','信息','数据','云智','物联'),
        '有限公司'
    ),
    ELT(1 + MOD(s.n, 15), '互联网','制造业','新能源','电子商务','金融服务','医疗健康','教育培训','房地产','物流运输','文化传媒','智能硬件','生物科技','餐饮连锁','汽车服务','农业科技'),
    ELT(1 + MOD(FLOOR(s.n / 10), 7), '官网','展会','转介绍','电话营销','广告投放','社交媒体','合作伙伴'),
    1 + MOD(s.n, 4),
    @u_max + 1 + MOD(s.n, 2000),
    CONCAT(
        ELT(1 + MOD(s.n, 10), '北京市','上海市','广州市','深圳市','杭州市','南京市','成都市','武汉市','西安市','厦门市'),
        ELT(1 + MOD(FLOOR(s.n / 10), 8), '高新区','经济开发区','朝阳区','海淀区','工业园区','科技园区','中心商务区','软件园'),
        ELT(1 + MOD(FLOOR(s.n / 80), 8), '创业路','科技大道','中山路','人民大道','长江路','世纪大道','建设路','兴业街'),
        1 + MOD(s.n, 300), '号'
    ),
    DATE_SUB(NOW(), INTERVAL MOD(s.n, 365) DAY),
    NOW(),
    b'0'
FROM num_seq s;

-- ------------------------------------------------------------
-- 3. 联系人 100,000 条：每个客户 1 个主联系人
-- ------------------------------------------------------------
INSERT INTO contacts (customer_id, name, phone, email, position, is_primary, created_at, updated_at, deleted_at)
SELECT
    @c_max + 1 + s.n,
    CONCAT(
        ELT(1 + MOD(s.n, 10), '王','李','张','刘','陈','杨','赵','黄','周','吴'),
        ELT(1 + MOD(FLOOR(s.n / 10), 20), '建国','丽娟','志强','秀梅','海燕','晓东','文博','雅婷','俊杰','梦琪','浩然','思远','嘉怡','明辉','子涵','雨欣','天佑','欣怡','宇轩','雅雯')
    ),
    CONCAT('139', LPAD(10000000 + s.n, 8, '0')),
    CONCAT('contact', @c_max + 1 + s.n, '@', ELT(1 + MOD(s.n, 5), 'example.com','demo.cn','test-corp.com','sample.net','bizmail.com')),
    ELT(1 + MOD(FLOOR(s.n / 10), 8), '总经理','采购经理','技术总监','销售总监','财务总监','运营总监','CEO','项目经理'),
    1,
    DATE_SUB(NOW(), INTERVAL MOD(s.n, 60) DAY),
    NOW(),
    b'0'
FROM num_seq s;

-- ------------------------------------------------------------
-- 4. 跟进记录 100,000 条：每个客户 1 条，sales_id = 客户负责人
-- ------------------------------------------------------------
INSERT INTO follow_ups (customer_id, contact_id, sales_id, content, next_follow_date, created_at, deleted_at)
SELECT
    @c_max + 1 + s.n,
    @c_max + 1 + s.n,
    @u_max + 1 + MOD(s.n, 2000),
    ELT(1 + MOD(s.n, 6),
        '首次电话接触，客户对产品有初步兴趣，约定下周详谈',
        '上门拜访，演示了核心功能，客户反馈良好',
        '已发送详细报价方案，等待客户内部评审',
        '客户提出定制化需求，正在与技术团队评估可行性',
        '商务条款进入最终谈判阶段，预计本月内签约',
        '成交后回访，客户满意度较高，探讨后续增购意向'
    ),
    DATE_ADD(CURRENT_DATE, INTERVAL (1 + MOD(s.n, 30)) DAY),
    DATE_SUB(NOW(), INTERVAL MOD(s.n, 60) DAY),
    b'0'
FROM num_seq s;

-- ------------------------------------------------------------
-- 5. 客户标签 100,000 条：每个客户 1 个标签
-- ------------------------------------------------------------
INSERT INTO customer_tags (customer_id, tag_name, created_at, deleted_at)
SELECT
    @c_max + 1 + s.n,
    ELT(1 + MOD(s.n, 8), 'VIP','重点客户','潜在客户','急需跟进','长期合作','新客户','高价值','待激活'),
    NOW(),
    b'0'
FROM num_seq s;

COMMIT;

-- ------------------------------------------------------------
-- 验证：查看本次插入的数量
-- ------------------------------------------------------------
SELECT 'users' AS tbl, COUNT(*) AS cnt
  FROM users WHERE username LIKE 'seed_big\_user\_%'
UNION ALL
SELECT 'customers', COUNT(*)
  FROM customers WHERE owner_id BETWEEN @u_max + 1 AND @u_max + 2000
UNION ALL
SELECT 'contacts', COUNT(*)
  FROM contacts WHERE customer_id BETWEEN @c_max + 1 AND @c_max + 100000
UNION ALL
SELECT 'follow_ups', COUNT(*)
  FROM follow_ups WHERE customer_id BETWEEN @c_max + 1 AND @c_max + 100000
UNION ALL
SELECT 'customer_tags', COUNT(*)
  FROM customer_tags WHERE customer_id BETWEEN @c_max + 1 AND @c_max + 100000;

DROP TEMPORARY TABLE num_seq;

-- ============================================================
-- 【清理块】如需重跑本脚本，按顺序取消注释后执行
-- （先删子表，再删客户，最后删用户；均为物理删除，仅针对本脚本数据）
-- ============================================================
-- DELETE FROM customer_tags WHERE customer_id BETWEEN @c_max + 1 AND @c_max + 100000;
-- DELETE FROM follow_ups    WHERE customer_id BETWEEN @c_max + 1 AND @c_max + 100000;
-- DELETE FROM contacts      WHERE customer_id BETWEEN @c_max + 1 AND @c_max + 100000;
-- DELETE FROM customers     WHERE owner_id BETWEEN @u_max + 1 AND @u_max + 2000;
-- DELETE FROM users         WHERE username LIKE 'seed_big\_user\_%';
