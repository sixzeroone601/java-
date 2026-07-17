-- ============================================
-- 企业级进销存管理系统数据库初始化脚本
-- ============================================

-- 1. 系统用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '登录账号',
    `password` VARCHAR(255) NOT NULL COMMENT '加密后的密码',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 2. 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 3. 权限表
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `perm_code` VARCHAR(100) NOT NULL COMMENT '权限编码',
    `perm_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
    `menu_type` TINYINT DEFAULT 1 COMMENT '类型: 1-菜单, 2-按钮',
    `url` VARCHAR(255) DEFAULT NULL COMMENT '菜单URL',
    `icon` VARCHAR(50) DEFAULT NULL COMMENT '菜单图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_perm_code` (`perm_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 4. 用户角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 5. 角色权限关联表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 6. 商品表
CREATE TABLE IF NOT EXISTS `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `product_code` VARCHAR(50) NOT NULL COMMENT '商品编码',
    `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `product_type` VARCHAR(50) DEFAULT NULL COMMENT '商品类型',
    `specification` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit` VARCHAR(20) DEFAULT '件' COMMENT '单位',
    `price` DECIMAL(18,2) DEFAULT 0 COMMENT '单价',
    `cost_price` DECIMAL(18,2) DEFAULT 0 COMMENT '成本价',
    `min_stock` INT DEFAULT 0 COMMENT '最低库存',
    `max_stock` INT DEFAULT 1000 COMMENT '最高库存',
    `batch_required` TINYINT DEFAULT 0 COMMENT '是否需要批次管理: 0-否, 1-是',
    `serial_required` TINYINT DEFAULT 0 COMMENT '是否需要序列号: 0-否, 1-是',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_code` (`product_code`),
    KEY `idx_product_type` (`product_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 7. 仓库表
CREATE TABLE IF NOT EXISTS `warehouse` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '仓库ID',
    `warehouse_code` VARCHAR(50) NOT NULL COMMENT '仓库编码',
    `warehouse_name` VARCHAR(100) NOT NULL COMMENT '仓库名称',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '仓库地址',
    `manager` VARCHAR(50) DEFAULT NULL COMMENT '仓库管理员',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_warehouse_code` (`warehouse_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库表';

-- 8. 货位表
CREATE TABLE IF NOT EXISTS `location` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '货位ID',
    `location_code` VARCHAR(50) NOT NULL COMMENT '货位编码',
    `warehouse_id` BIGINT NOT NULL COMMENT '所属仓库ID',
    `location_name` VARCHAR(100) DEFAULT NULL COMMENT '货位名称',
    `row_no` VARCHAR(20) DEFAULT NULL COMMENT '行号',
    `col_no` VARCHAR(20) DEFAULT NULL COMMENT '列号',
    `level_no` VARCHAR(20) DEFAULT NULL COMMENT '层号',
    `capacity` INT DEFAULT 0 COMMENT '容量',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_location_code` (`location_code`),
    KEY `idx_warehouse_id` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='货位表';

-- 9. 供应商表
CREATE TABLE IF NOT EXISTS `supplier` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '供应商ID',
    `supplier_code` VARCHAR(50) NOT NULL COMMENT '供应商编码',
    `supplier_name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
    `contact` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
    `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '开户行',
    `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
    `tax_no` VARCHAR(50) DEFAULT NULL COMMENT '税号',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_supplier_code` (`supplier_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 10. 客户表
CREATE TABLE IF NOT EXISTS `customer` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '客户ID',
    `customer_code` VARCHAR(50) NOT NULL COMMENT '客户编码',
    `customer_name` VARCHAR(100) NOT NULL COMMENT '客户名称',
    `contact` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
    `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '开户行',
    `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
    `tax_no` VARCHAR(50) DEFAULT NULL COMMENT '税号',
    `credit_limit` DECIMAL(18,2) DEFAULT 0 COMMENT '信用额度',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_customer_code` (`customer_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- 11. 采购订单表
CREATE TABLE IF NOT EXISTS `purchase_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '采购订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '采购订单号',
    `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
    `warehouse_id` BIGINT NOT NULL COMMENT '入库仓库ID',
    `total_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '订单总额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核, 1-审核通过, 2-已入库, 3-已取消, 4-已完成',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_supplier_id` (`supplier_id`),
    KEY `idx_warehouse_id` (`warehouse_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单表';

-- 12. 采购订单明细表
CREATE TABLE IF NOT EXISTS `purchase_order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `order_id` BIGINT NOT NULL COMMENT '采购订单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_code` VARCHAR(50) NOT NULL COMMENT '商品编码',
    `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `specification` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit` VARCHAR(20) DEFAULT '件' COMMENT '单位',
    `quantity` INT NOT NULL COMMENT '采购数量',
    `price` DECIMAL(18,2) NOT NULL COMMENT '单价',
    `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
    `received_quantity` INT DEFAULT 0 COMMENT '已入库数量',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单明细表';

-- 13. 采购入库单表
CREATE TABLE IF NOT EXISTS `purchase_receipt` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '入库单ID',
    `receipt_no` VARCHAR(50) NOT NULL COMMENT '入库单号',
    `order_id` BIGINT NOT NULL COMMENT '关联采购订单ID',
    `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
    `warehouse_id` BIGINT NOT NULL COMMENT '入库仓库ID',
    `total_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '入库总额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核, 1-审核通过, 2-已取消',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_receipt_no` (`receipt_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_warehouse_id` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购入库单表';

-- 14. 采购入库明细表
CREATE TABLE IF NOT EXISTS `purchase_receipt_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `receipt_id` BIGINT NOT NULL COMMENT '入库单ID',
    `order_item_id` BIGINT DEFAULT NULL COMMENT '关联采购订单明细ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_code` VARCHAR(50) NOT NULL COMMENT '商品编码',
    `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `specification` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit` VARCHAR(20) DEFAULT '件' COMMENT '单位',
    `quantity` INT NOT NULL COMMENT '入库数量',
    `price` DECIMAL(18,2) NOT NULL COMMENT '单价',
    `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
    `location_id` BIGINT DEFAULT NULL COMMENT '入库货位ID',
    `batch_no` VARCHAR(50) DEFAULT NULL COMMENT '批次号',
    `expiry_date` DATE DEFAULT NULL COMMENT '有效期至',
    `serial_no` VARCHAR(100) DEFAULT NULL COMMENT '序列号',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_receipt_id` (`receipt_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购入库明细表';

-- 15. 付款单表
CREATE TABLE IF NOT EXISTS `payment_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '付款单ID',
    `payment_no` VARCHAR(50) NOT NULL COMMENT '付款单号',
    `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '关联采购订单ID',
    `receipt_id` BIGINT DEFAULT NULL COMMENT '关联入库单ID',
    `amount` DECIMAL(18,2) NOT NULL COMMENT '付款金额',
    `payment_type` VARCHAR(20) DEFAULT 'transfer' COMMENT '付款方式: transfer-转账, cash-现金, cheque-支票',
    `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '付款银行',
    `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '付款账号',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核, 1-审核通过, 2-已付款, 3-已取消',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `pay_time` DATETIME DEFAULT NULL COMMENT '付款时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payment_no` (`payment_no`),
    KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='付款单表';

-- 16. 销售订单表
CREATE TABLE IF NOT EXISTS `sales_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '销售订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '销售订单号',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `warehouse_id` BIGINT NOT NULL COMMENT '出库仓库ID',
    `total_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '订单总额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核, 1-审核通过(已锁库), 2-已出库, 3-已发货, 4-已完成, 5-已取消',
    `locked` TINYINT DEFAULT 0 COMMENT '是否已锁库: 0-未锁库, 1-已锁库',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_warehouse_id` (`warehouse_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单表';

-- 17. 销售订单明细表
CREATE TABLE IF NOT EXISTS `sales_order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `order_id` BIGINT NOT NULL COMMENT '销售订单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_code` VARCHAR(50) NOT NULL COMMENT '商品编码',
    `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `specification` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit` VARCHAR(20) DEFAULT '件' COMMENT '单位',
    `quantity` INT NOT NULL COMMENT '销售数量',
    `price` DECIMAL(18,2) NOT NULL COMMENT '单价',
    `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
    `locked_quantity` INT DEFAULT 0 COMMENT '已锁库数量',
    `delivered_quantity` INT DEFAULT 0 COMMENT '已出库数量',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单明细表';

-- 18. 出库单表
CREATE TABLE IF NOT EXISTS `delivery_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '出库单ID',
    `delivery_no` VARCHAR(50) NOT NULL COMMENT '出库单号',
    `order_id` BIGINT NOT NULL COMMENT '关联销售订单ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `warehouse_id` BIGINT NOT NULL COMMENT '出库仓库ID',
    `total_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '出库总额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核, 1-审核通过, 2-已取消',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_delivery_no` (`delivery_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_warehouse_id` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单表';

-- 19. 出库明细表
CREATE TABLE IF NOT EXISTS `delivery_order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `delivery_id` BIGINT NOT NULL COMMENT '出库单ID',
    `order_item_id` BIGINT DEFAULT NULL COMMENT '关联销售订单明细ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_code` VARCHAR(50) NOT NULL COMMENT '商品编码',
    `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `specification` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit` VARCHAR(20) DEFAULT '件' COMMENT '单位',
    `quantity` INT NOT NULL COMMENT '出库数量',
    `price` DECIMAL(18,2) NOT NULL COMMENT '单价',
    `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
    `location_id` BIGINT DEFAULT NULL COMMENT '出库货位ID',
    `batch_no` VARCHAR(50) DEFAULT NULL COMMENT '批次号',
    `serial_no` VARCHAR(100) DEFAULT NULL COMMENT '序列号',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_delivery_id` (`delivery_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库明细表';

-- 20. 发货单表
CREATE TABLE IF NOT EXISTS `shipping_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '发货单ID',
    `shipping_no` VARCHAR(50) NOT NULL COMMENT '发货单号',
    `delivery_id` BIGINT NOT NULL COMMENT '关联出库单ID',
    `order_id` BIGINT NOT NULL COMMENT '关联销售订单ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `carrier` VARCHAR(100) DEFAULT NULL COMMENT '物流公司',
    `tracking_no` VARCHAR(100) DEFAULT NULL COMMENT '物流单号',
    `shipping_address` VARCHAR(255) NOT NULL COMMENT '发货地址',
    `receiver` VARCHAR(50) NOT NULL COMMENT '收货人',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待发货, 1-已发货, 2-已签收',
    `shipping_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `sign_time` DATETIME DEFAULT NULL COMMENT '签收时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_shipping_no` (`shipping_no`),
    KEY `idx_delivery_id` (`delivery_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发货单表';

-- 21. 收款单表
CREATE TABLE IF NOT EXISTS `collection_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收款单ID',
    `collection_no` VARCHAR(50) NOT NULL COMMENT '收款单号',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '关联销售订单ID',
    `amount` DECIMAL(18,2) NOT NULL COMMENT '收款金额',
    `payment_type` VARCHAR(20) DEFAULT 'transfer' COMMENT '收款方式: transfer-转账, cash-现金, cheque-支票',
    `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '收款银行',
    `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '收款账号',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核, 1-审核通过, 2-已收款, 3-已取消',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `receive_time` DATETIME DEFAULT NULL COMMENT '收款时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_collection_no` (`collection_no`),
    KEY `idx_customer_id` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收款单表';

-- 22. 库存表
CREATE TABLE IF NOT EXISTS `inventory` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '库存ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_code` VARCHAR(50) NOT NULL COMMENT '商品编码',
    `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
    `location_id` BIGINT DEFAULT NULL COMMENT '货位ID',
    `quantity` INT DEFAULT 0 COMMENT '库存数量',
    `locked_quantity` INT DEFAULT 0 COMMENT '已锁库数量',
    `available_quantity` INT DEFAULT 0 COMMENT '可用数量',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_warehouse_location` (`product_id`, `warehouse_id`, `location_id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_warehouse_id` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 23. 库存批次表
CREATE TABLE IF NOT EXISTS `inventory_batch` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '批次ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
    `location_id` BIGINT DEFAULT NULL COMMENT '货位ID',
    `batch_no` VARCHAR(50) NOT NULL COMMENT '批次号',
    `quantity` INT DEFAULT 0 COMMENT '批次数量',
    `locked_quantity` INT DEFAULT 0 COMMENT '已锁库数量',
    `available_quantity` INT DEFAULT 0 COMMENT '可用数量',
    `expiry_date` DATE DEFAULT NULL COMMENT '有效期至',
    `production_date` DATE DEFAULT NULL COMMENT '生产日期',
    `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_batch_product_warehouse` (`batch_no`, `product_id`, `warehouse_id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_batch_no` (`batch_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存批次表';

-- 24. 库存锁单表
CREATE TABLE IF NOT EXISTS `inventory_lock` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '锁单ID',
    `lock_no` VARCHAR(50) NOT NULL COMMENT '锁单号',
    `order_type` VARCHAR(20) NOT NULL COMMENT '订单类型: sales-销售订单',
    `order_id` BIGINT NOT NULL COMMENT '关联订单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
    `location_id` BIGINT DEFAULT NULL COMMENT '货位ID',
    `batch_no` VARCHAR(50) DEFAULT NULL COMMENT '批次号',
    `quantity` INT NOT NULL COMMENT '锁库数量',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-锁定中, 1-已解锁, 2-已扣减',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_lock_no` (`lock_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存锁单表';

-- 25. 库存预警表
CREATE TABLE IF NOT EXISTS `inventory_warning` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预警ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
    `warning_type` TINYINT NOT NULL COMMENT '预警类型: 1-库存不足, 2-库存超上限',
    `current_quantity` INT NOT NULL COMMENT '当前数量',
    `threshold_quantity` INT NOT NULL COMMENT '预警阈值',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-未处理, 1-已处理',
    `handler_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警表';

-- 26. 会计凭证表
CREATE TABLE IF NOT EXISTS `accounting_voucher` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '凭证ID',
    `voucher_no` VARCHAR(50) NOT NULL COMMENT '凭证号',
    `voucher_type` VARCHAR(20) NOT NULL COMMENT '凭证类型: purchase-采购, sales-销售, receipt-入库, delivery-出库',
    `business_type` VARCHAR(20) NOT NULL COMMENT '业务类型',
    `business_id` BIGINT NOT NULL COMMENT '关联业务ID',
    `total_debit` DECIMAL(18,2) DEFAULT 0 COMMENT '借方总额',
    `total_credit` DECIMAL(18,2) DEFAULT 0 COMMENT '贷方总额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-草稿, 1-已审核, 2-已过账',
    `period` VARCHAR(6) NOT NULL COMMENT '会计期间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_voucher_no` (`voucher_no`),
    KEY `idx_business_type_id` (`business_type`, `business_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会计凭证表';

-- 27. 凭证分录表
CREATE TABLE IF NOT EXISTS `voucher_entry` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分录ID',
    `voucher_id` BIGINT NOT NULL COMMENT '凭证ID',
    `account_code` VARCHAR(50) NOT NULL COMMENT '科目编码',
    `account_name` VARCHAR(100) NOT NULL COMMENT '科目名称',
    `debit` DECIMAL(18,2) DEFAULT 0 COMMENT '借方金额',
    `credit` DECIMAL(18,2) DEFAULT 0 COMMENT '贷方金额',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '摘要',
    `line_no` INT DEFAULT 0 COMMENT '行号',
    PRIMARY KEY (`id`),
    KEY `idx_voucher_id` (`voucher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='凭证分录表';

-- 28. 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT NOT NULL COMMENT '操作人ID',
    `username` VARCHAR(50) NOT NULL COMMENT '操作人账号',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
    `action` VARCHAR(50) NOT NULL COMMENT '操作动作',
    `content` VARCHAR(500) DEFAULT NULL COMMENT '操作内容',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT '操作IP',
    `result` TINYINT DEFAULT 1 COMMENT '操作结果: 0-失败, 1-成功',
    `error_msg` VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_module` (`module`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 29. 数据对账表
CREATE TABLE IF NOT EXISTS `reconciliation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '对账ID',
    `reconciliation_no` VARCHAR(50) NOT NULL COMMENT '对账单号',
    `type` VARCHAR(20) NOT NULL COMMENT '对账类型: inventory-库存账, financial-财务账',
    `period` VARCHAR(6) NOT NULL COMMENT '对账期间',
    `total_count` INT DEFAULT 0 COMMENT '总记录数',
    `match_count` INT DEFAULT 0 COMMENT '匹配记录数',
    `mismatch_count` INT DEFAULT 0 COMMENT '不匹配记录数',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-进行中, 1-完成, 2-有差异',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_reconciliation_no` (`reconciliation_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据对账表';

-- 30. 对账差异明细表
CREATE TABLE IF NOT EXISTS `reconciliation_detail` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '差异ID',
    `reconciliation_id` BIGINT NOT NULL COMMENT '对账ID',
    `business_key` VARCHAR(100) NOT NULL COMMENT '业务主键',
    `business_type` VARCHAR(50) DEFAULT NULL COMMENT '业务类型',
    `expected_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '期望金额',
    `actual_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '实际金额',
    `diff_amount` DECIMAL(18,2) DEFAULT 0 COMMENT '差异金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-未处理, 1-已确认, 2-已调整',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_reconciliation_id` (`reconciliation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账差异明细表';

-- ==================== 初始化数据 ====================

-- 初始化角色
INSERT INTO `sys_role` (`role_code`, `role_name`, `description`) VALUES
('admin', '管理员', '系统管理员，拥有全部权限'),
('purchaser', '采购员', '采购相关操作权限'),
('warehouse', '仓库管理员', '仓库管理相关操作权限'),
('sales', '销售员', '销售相关操作权限'),
('finance', '财务人员', '财务相关操作权限');

-- 初始化管理员用户
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `status`) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '系统管理员', 1);

-- 初始化管理员角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1);

-- 初始化基础权限
INSERT INTO `sys_permission` (`perm_code`, `perm_name`, `parent_id`, `menu_type`, `url`, `icon`) VALUES
('dashboard', '仪表板', 0, 1, '/dashboard', 'bi-layout-dashboard'),
('purchase', '采购管理', 0, 1, '/purchase', 'bi-cart-plus'),
('purchase_order', '采购订单', 2, 1, '/purchase/order', 'bi-file-text'),
('purchase_receipt', '采购入库', 2, 1, '/purchase/receipt', 'bi-box-seam'),
('purchase_payment', '付款管理', 2, 1, '/purchase/payment', 'bi-credit-card'),
('sales', '销售管理', 0, 1, '/sales', 'bi-shopping-bag'),
('sales_order', '销售订单', 6, 1, '/sales/order', 'bi-file-text'),
('sales_delivery', '出库管理', 6, 1, '/sales/delivery', 'bi-truck'),
('sales_shipping', '发货管理', 6, 1, '/sales/shipping', 'bi-send'),
('sales_collection', '收款管理', 6, 1, '/sales/collection', 'bi-wallet'),
('inventory', '库存管理', 0, 1, '/inventory', 'bi-archive'),
('inventory_current', '当前库存', 11, 1, '/inventory/current', 'bi-stack'),
('inventory_batch', '批次管理', 11, 1, '/inventory/batch', 'bi-tags'),
('inventory_warning', '库存预警', 11, 1, '/inventory/warning', 'bi-alert-triangle'),
('finance', '财务管理', 0, 1, '/finance', 'bi-cash-stack'),
('finance_voucher', '会计凭证', 15, 1, '/finance/voucher', 'bi-file-earmark-text'),
('finance_reconciliation', '数据对账', 15, 1, '/finance/reconciliation', 'bi-file-diff'),
('system', '系统管理', 0, 1, '/system', 'bi-gear'),
('system_user', '用户管理', 18, 1, '/system/user', 'bi-people'),
('system_role', '角色管理', 18, 1, '/system/role', 'bi-person-check'),
('system_permission', '权限管理', 18, 1, '/system/permission', 'bi-shield-check');

-- 初始化管理员权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19), (1, 20), (1, 21);

-- 初始化仓库
INSERT INTO `warehouse` (`warehouse_code`, `warehouse_name`, `address`) VALUES
('WH001', '主仓库', '北京市朝阳区建国路100号'),
('WH002', '华东仓库', '上海市浦东新区陆家嘴环路1000号');

-- 初始化货位
INSERT INTO `location` (`location_code`, `warehouse_id`, `location_name`) VALUES
('LOC001', 1, 'A区-01-01'),
('LOC002', 1, 'A区-01-02'),
('LOC003', 1, 'B区-01-01'),
('LOC004', 2, 'A区-01-01');

-- 初始化供应商
INSERT INTO `supplier` (`supplier_code`, `supplier_name`, `contact`, `phone`) VALUES
('SP001', '深圳科技有限公司', '张三', '13800138000'),
('SP002', '上海贸易有限公司', '李四', '13900139000');

-- 初始化客户
INSERT INTO `customer` (`customer_code`, `customer_name`, `contact`, `phone`) VALUES
('CU001', '北京商贸有限公司', '王五', '13700137000'),
('CU002', '广州实业有限公司', '赵六', '13600136000');

-- 初始化商品
INSERT INTO `product` (`product_code`, `product_name`, `product_type`, `specification`, `unit`, `price`, `cost_price`, `min_stock`, `max_stock`) VALUES
('P001', '蓝牙耳机', '电子产品', 'TWS-01', '个', 199.00, 150.00, 10, 500),
('P002', 'USB数据线', '电子产品', 'Type-C 1m', '条', 29.00, 18.00, 50, 1000),
('P003', '充电宝', '电子产品', '20000mAh', '个', 129.00, 85.00, 20, 300);

-- 初始化库存
INSERT INTO `inventory` (`product_id`, `product_code`, `warehouse_id`, `location_id`, `quantity`, `locked_quantity`, `available_quantity`) VALUES
(1, 'P001', 1, 1, 100, 0, 100),
(2, 'P002', 1, 2, 500, 0, 500),
(3, 'P003', 1, 3, 200, 0, 200),
(1, 'P001', 2, 4, 50, 0, 50);