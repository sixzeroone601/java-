-- ============================================================
-- CRM 模拟数据脚本：生成 1000 条客户及其关联数据
-- 目标库：simple_crm     字符集：utf8mb4
-- ------------------------------------------------------------
-- 生成内容（全部为正常数据 deleted_at = b'0'）：
--   users          50 条   （销售/主管，用户名 seed_user_001 ~ seed_user_050）
--   customers    1000 条   （★ 本脚本的"1000 条模拟数据"主体）
--   contacts     1000 条   （每个客户 1 个主联系人）
--   follow_ups   1000 条   （每个客户 1 条跟进记录）
--   customer_tags 1000 条  （每个客户 1 个标签）
-- ------------------------------------------------------------
-- 使用方式（在项目目录下）：
--   mysql -uroot -p simple_crm -e "source CRM/mock_data_1000.sql"
-- 说明：
--   1) 全部采用集合式 INSERT...SELECT + 递归 CTE 生成，无需逐条书写。
--   2) 密码哈希对应明文 123456（与项目现有种子用户一致）。
--   3) 子表通过"客户的 owner_id 属于本脚本新建用户"来精确定位本次插入的客户，
--      不会误伤库中已有数据。
--   4) 想改数量：把两处客户生成的  n < 1000  改成目标条数即可。
--   5) 本脚本设计为"运行一次"。重复运行会因 users.username 唯一约束报错，
--      如需重跑，请先执行文件末尾【清理块】。
-- ============================================================

SET NAMES utf8mb4;
SET SESSION cte_max_recursion_depth = 100000;

START TRANSACTION;

-- ------------------------------------------------------------
-- 1. 用户（50 名销售/主管），用户名带 seed_ 前缀便于识别与清理
-- ------------------------------------------------------------
INSERT INTO users (username, password_hash, real_name, role, status, created_at, updated_at, deleted_at)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 50
)
SELECT
    CONCAT('seed_user_', LPAD(n, 3, '0')),
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa',
    CONCAT(
        ELT(1 + MOD(n, 10), '王','李','张','刘','陈','杨','赵','黄','周','吴'),
        ELT(1 + MOD(n, 20), '伟','芳','娜','秀英','敏','静','丽','强','磊','军','洋','勇','艳','杰','娟','涛','明','超','秀兰','霞')
    ),
    ELT(1 + MOD(n, 5), 'sales','sales','sales','manager','admin'),
    1,
    NOW(),
    NOW(),
    b'0'
FROM seq;

-- ------------------------------------------------------------
-- 2. 客户 1000 条；owner_id 关联到上面新建的 50 名用户
-- ------------------------------------------------------------
INSERT INTO customers (name, industry, source, status, owner_id, address, created_at, updated_at, deleted_at)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 1000
)
SELECT
    CONCAT(
        ELT(1 + MOD(n, 10),        '北京','上海','广州','深圳','杭州','南京','成都','武汉','西安','厦门'),
        ELT(1 + MOD(n, 20),        '华兴','宏图','瑞泽','联创','鼎盛','中科','天成','博远','金辉','恒信','嘉禾','卓越','信达','锐驰','星辰','合众','云顶','正和','东方','普天'),
        ELT(1 + MOD(FLOOR(n/10), 10), '科技','数码','智能','网络','电子','软件','信息','数据','云智','物联'),
        '有限公司'
    ),
    ELT(1 + MOD(n, 15), '互联网','制造业','新能源','电子商务','金融服务','医疗健康','教育培训','房地产','物流运输','文化传媒','智能硬件','生物科技','餐饮连锁','汽车服务','农业科技'),
    ELT(1 + MOD(n, 7),  '官网','展会','转介绍','电话营销','广告投放','社交媒体','合作伙伴'),
    1 + MOD(n, 4),
    (SELECT u.id FROM users u
       WHERE u.username = CONCAT('seed_user_', LPAD(1 + MOD(n, 50), 3, '0'))
         AND u.deleted_at = b'0' LIMIT 1),
    CONCAT(
        ELT(1 + MOD(n, 10), '北京市','上海市','广州市','深圳市','杭州市','南京市','成都市','武汉市','西安市','厦门市'),
        ELT(1 + MOD(n, 8),  '高新区','经济开发区','朝阳区','海淀区','工业园区','科技园区','中心商务区','软件园'),
        ELT(1 + MOD(n, 8),  '创业路','科技大道','中山路','人民大道','长江路','世纪大道','建设路','兴业街'),
        1 + MOD(n, 300), '号'
    ),
    DATE_SUB(NOW(), INTERVAL MOD(n, 180) DAY),
    NOW(),
    b'0'
FROM seq;

-- ------------------------------------------------------------
-- 3. 联系人：为本次新建的每个客户生成 1 个主联系人
--    通过 owner_id 属于新建用户，精确锁定本次插入的客户
-- ------------------------------------------------------------
INSERT INTO contacts (customer_id, name, phone, email, position, is_primary, created_at, updated_at, deleted_at)
SELECT
    c.id,
    CONCAT(
        ELT(1 + MOD(c.id, 10), '王','李','张','刘','陈','杨','赵','黄','周','吴'),
        ELT(1 + MOD(c.id, 20), '建国','丽娟','志强','秀梅','海燕','晓东','文博','雅婷','俊杰','梦琪','浩然','思远','嘉怡','明辉','子涵','雨欣','天佑','欣怡','宇轩','雅雯')
    ),
    CONCAT('138', LPAD(MOD(c.id * 7, 100000000), 8, '0')),
    CONCAT('contact', c.id, '@', ELT(1 + MOD(c.id, 5), 'example.com','demo.cn','test-corp.com','sample.net','bizmail.com')),
    ELT(1 + MOD(c.id, 8), '总经理','采购经理','技术总监','销售总监','财务总监','运营总监','CEO','项目经理'),
    1,
    c.created_at,
    NOW(),
    b'0'
FROM customers c
WHERE c.owner_id IN (SELECT id FROM users WHERE username LIKE 'seed\_user\_%');

-- ------------------------------------------------------------
-- 4. 跟进记录：每个客户 1 条；sales_id = 该客户负责人
-- ------------------------------------------------------------
INSERT INTO follow_ups (customer_id, contact_id, sales_id, content, next_follow_date, created_at, deleted_at)
SELECT
    c.id,
    NULL,
    c.owner_id,
    ELT(1 + MOD(c.id, 6),
        '首次电话接触，客户对产品有初步兴趣，约定下周详谈',
        '上门拜访，演示了核心功能，客户反馈良好',
        '已发送详细报价方案，等待客户内部评审',
        '客户提出定制化需求，正在与技术团队评估可行性',
        '商务条款进入最终谈判阶段，预计本月内签约',
        '成交后回访，客户满意度较高，探讨后续增购意向'
    ),
    DATE_ADD(CURRENT_DATE, INTERVAL (1 + MOD(c.id, 30)) DAY),
    DATE_SUB(NOW(), INTERVAL MOD(c.id, 60) DAY),
    b'0'
FROM customers c
WHERE c.owner_id IN (SELECT id FROM users WHERE username LIKE 'seed\_user\_%');

-- ------------------------------------------------------------
-- 5. 客户标签：每个客户 1 个标签
-- ------------------------------------------------------------
INSERT INTO customer_tags (customer_id, tag_name, created_at, deleted_at)
SELECT
    c.id,
    ELT(1 + MOD(c.id, 8), 'VIP','重点客户','潜在客户','急需跟进','长期合作','新客户','高价值','待激活'),
    NOW(),
    b'0'
FROM customers c
WHERE c.owner_id IN (SELECT id FROM users WHERE username LIKE 'seed\_user\_%');

COMMIT;

-- ------------------------------------------------------------
-- 验证（可选）：查看本次插入的数量
-- ------------------------------------------------------------
-- SELECT COUNT(*) AS seed_users FROM users WHERE username LIKE 'seed\_user\_%';
-- SELECT COUNT(*) AS seed_customers FROM customers WHERE owner_id IN (SELECT id FROM users WHERE username LIKE 'seed\_user\_%');

-- ============================================================
-- 【清理块】如需重跑本脚本，先按顺序取消注释并执行以下语句
-- （先删子表，再删客户，最后删用户；均为物理删除，仅针对本脚本数据）
-- ============================================================
-- DELETE FROM customer_tags WHERE customer_id IN (SELECT id FROM customers WHERE owner_id IN (SELECT id FROM users WHERE username LIKE 'seed\_user\_%'));
-- DELETE FROM contacts      WHERE customer_id IN (SELECT id FROM customers WHERE owner_id IN (SELECT id FROM users WHERE username LIKE 'seed\_user\_%'));
-- DELETE FROM follow_ups    WHERE customer_id IN (SELECT id FROM customers WHERE owner_id IN (SELECT id FROM users WHERE username LIKE 'seed\_user\_%'));
-- DELETE FROM customers     WHERE owner_id IN (SELECT id FROM users WHERE username LIKE 'seed\_user\_%');
-- DELETE FROM users         WHERE username LIKE 'seed\_user\_%';
