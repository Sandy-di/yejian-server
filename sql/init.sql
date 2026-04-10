-- ================================================
-- 业鉴后端数据库初始化脚本
-- ================================================

CREATE DATABASE IF NOT EXISTS yejian DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE yejian;

-- ================================================
-- 系统表（不参与多租户过滤）
-- ================================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    openid VARCHAR(64) NOT NULL COMMENT '微信openid',
    unionid VARCHAR(64) DEFAULT NULL COMMENT '微信unionid',
    name VARCHAR(64) DEFAULT '新用户' COMMENT '姓名',
    phone VARCHAR(32) DEFAULT NULL COMMENT '手机号（脱敏）',
    phone_encrypted VARCHAR(128) DEFAULT NULL COMMENT '手机号（加密）',
    avatar VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    role VARCHAR(32) NOT NULL DEFAULT 'owner' COMMENT '角色: owner/property/committee/super_admin',
    verify_level TINYINT NOT NULL DEFAULT 0 COMMENT '核验等级 L0-L4',
    community_id BIGINT DEFAULT NULL COMMENT '所属社区ID',
    building VARCHAR(128) DEFAULT NULL COMMENT '楼栋单元房号',
    area DECIMAL(10,2) DEFAULT NULL COMMENT '房产面积(㎡)',
    property_cert_status VARCHAR(32) DEFAULT NULL COMMENT '房产证认证状态',
    join_date DATETIME DEFAULT NULL COMMENT '入住日期',
    session_key VARCHAR(128) DEFAULT NULL COMMENT '微信session_key',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_openid (openid),
    KEY idx_community (community_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 社区/小区表
CREATE TABLE IF NOT EXISTS sys_community (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    name VARCHAR(128) NOT NULL COMMENT '小区名称',
    address VARCHAR(512) DEFAULT NULL COMMENT '小区地址',
    total_area DECIMAL(12,2) DEFAULT 0 COMMENT '总建筑面积(㎡)',
    total_count INT DEFAULT 0 COMMENT '总户数',
    building_count INT DEFAULT 0 COMMENT '楼栋数',
    property_company VARCHAR(128) DEFAULT NULL COMMENT '物业公司',
    committee_head VARCHAR(64) DEFAULT NULL COMMENT '业委会主任',
    property_fee_unit_price DECIMAL(6,2) DEFAULT 2.50 COMMENT '物业费单价(元/㎡/月)',
    status VARCHAR(32) DEFAULT 'active' COMMENT '状态: active/inactive',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社区/小区表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(128) NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    description VARCHAR(256) DEFAULT NULL COMMENT '说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- ================================================
-- 业务表（参与多租户过滤，按 community_id 隔离）
-- ================================================

-- 投票表
CREATE TABLE IF NOT EXISTS biz_vote (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vote_no VARCHAR(64) NOT NULL COMMENT '投票编号',
    title VARCHAR(256) NOT NULL COMMENT '标题',
    type VARCHAR(32) NOT NULL COMMENT '类型: double_half/double_three_quarter',
    threshold DECIMAL(4,2) NOT NULL COMMENT '通过阈值',
    status VARCHAR(32) NOT NULL DEFAULT 'draft' COMMENT '状态: draft/active/closed/published',
    require_level TINYINT NOT NULL DEFAULT 2 COMMENT '最低核验等级',
    description TEXT COMMENT '描述',
    options JSON COMMENT '投票选项(JSON数组)',
    total_area DECIMAL(12,2) DEFAULT 0 COMMENT '总建筑面积',
    total_count INT DEFAULT 0 COMMENT '总户数',
    participated_area DECIMAL(12,2) DEFAULT 0 COMMENT '已参与面积',
    participated_count INT DEFAULT 0 COMMENT '已参与人数',
    results JSON COMMENT '投票结果',
    creator VARCHAR(64) COMMENT '发起人',
    community_id BIGINT NOT NULL COMMENT '社区ID',
    chain_hash VARCHAR(256) DEFAULT NULL COMMENT '区块链存证哈希',
    chain_time DATETIME DEFAULT NULL COMMENT '上链时间',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_community (community_id),
    KEY idx_status (status),
    UNIQUE KEY uk_vote_no (vote_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投票表';

-- 投票记录表
CREATE TABLE IF NOT EXISTS biz_vote_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vote_id BIGINT NOT NULL COMMENT '投票ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    option VARCHAR(256) NOT NULL COMMENT '选择的选项',
    user_area DECIMAL(10,2) DEFAULT 0 COMMENT '用户面积(快照)',
    community_id BIGINT NOT NULL COMMENT '社区ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_vote (vote_id),
    KEY idx_user (user_id),
    UNIQUE KEY uk_vote_user (vote_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投票记录表';

-- 报修工单表
CREATE TABLE IF NOT EXISTS biz_work_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(64) NOT NULL COMMENT '工单编号',
    title VARCHAR(256) NOT NULL COMMENT '标题',
    category VARCHAR(64) NOT NULL COMMENT '分类',
    status VARCHAR(32) NOT NULL DEFAULT 'submitted' COMMENT '状态',
    description TEXT COMMENT '描述',
    images JSON COMMENT '图片URL列表',
    voice VARCHAR(512) DEFAULT NULL COMMENT '语音文件URL',
    sla_start DATETIME COMMENT 'SLA起始时间',
    accept_time DATETIME COMMENT '接单时间',
    appointment_time VARCHAR(128) DEFAULT NULL COMMENT '预约时间',
    staff_name VARCHAR(64) DEFAULT NULL COMMENT '维修人员姓名',
    staff_phone VARCHAR(32) DEFAULT NULL COMMENT '维修人员电话',
    owner_name VARCHAR(64) DEFAULT NULL COMMENT '业主姓名',
    owner_phone VARCHAR(32) DEFAULT NULL COMMENT '业主电话',
    building VARCHAR(128) DEFAULT NULL COMMENT '楼栋位置',
    rating TINYINT DEFAULT NULL COMMENT '评分1-5',
    comment VARCHAR(512) DEFAULT NULL COMMENT '评价内容',
    complete_photos JSON COMMENT '完工照片',
    community_id BIGINT NOT NULL COMMENT '社区ID',
    owner_id BIGINT DEFAULT NULL COMMENT '业主用户ID',
    staff_id BIGINT DEFAULT NULL COMMENT '维修人员用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_community (community_id),
    KEY idx_status (status),
    KEY idx_owner (owner_id),
    UNIQUE KEY uk_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报修工单表';

-- 财务记录表
CREATE TABLE IF NOT EXISTS biz_finance_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    finance_no VARCHAR(64) NOT NULL COMMENT '编号',
    title VARCHAR(256) NOT NULL COMMENT '标题',
    category VARCHAR(64) NOT NULL COMMENT '分类',
    amount DECIMAL(12,2) NOT NULL COMMENT '金额',
    type VARCHAR(16) NOT NULL COMMENT '类型: income/expense',
    date DATETIME COMMENT '日期',
    description TEXT COMMENT '描述',
    vouchers JSON COMMENT '凭证文件URL列表',
    approved_by JSON COMMENT '审批人列表',
    status VARCHAR(32) NOT NULL DEFAULT 'pending_approval' COMMENT '状态',
    community_id BIGINT NOT NULL COMMENT '社区ID',
    chain_hash VARCHAR(256) DEFAULT NULL COMMENT '区块链存证哈希',
    chain_time DATETIME DEFAULT NULL COMMENT '上链时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_community (community_id),
    KEY idx_type (type),
    UNIQUE KEY uk_finance_no (finance_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='财务记录表';

-- 缴费记录表
CREATE TABLE IF NOT EXISTS biz_payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_no VARCHAR(64) NOT NULL COMMENT '编号',
    type VARCHAR(32) NOT NULL COMMENT '类型: property_fee/parking_fee/water_fee/electricity_fee',
    title VARCHAR(256) NOT NULL COMMENT '标题',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    area DECIMAL(10,2) DEFAULT NULL COMMENT '面积',
    unit_price DECIMAL(6,2) DEFAULT NULL COMMENT '单价',
    period VARCHAR(32) DEFAULT NULL COMMENT '周期',
    status VARCHAR(32) NOT NULL DEFAULT 'unpaid' COMMENT '状态: unpaid/paid/overdue',
    due_date DATE DEFAULT NULL COMMENT '到期日',
    paid_date DATETIME DEFAULT NULL COMMENT '支付日期',
    transaction_id VARCHAR(128) DEFAULT NULL COMMENT '微信支付交易号',
    community_id BIGINT NOT NULL COMMENT '社区ID',
    owner_id BIGINT NOT NULL COMMENT '业主用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_community (community_id),
    KEY idx_owner (owner_id),
    KEY idx_status (status),
    UNIQUE KEY uk_payment_no (payment_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='缴费记录表';

-- ================================================
-- 初始数据
-- ================================================

-- 示例社区
INSERT INTO sys_community (id, name, address, total_area, total_count, building_count, property_company, committee_head, property_fee_unit_price)
VALUES (1, '业鉴示范小区', '深圳市南山区科技园路1号', 125000.00, 500, 10, 'XX物业管理有限公司', '张某', 2.50);

-- 示例用户（密码：yejian123）
INSERT INTO sys_user (openid, name, phone, role, verify_level, community_id, building, area, property_cert_status)
VALUES
    ('dev_openid_owner', '赵先生', '139****1234', 'owner', 3, 1, '3号楼2单元1801', 125.00, '已认证'),
    ('dev_openid_property', '王经理', '138****5678', 'property', 4, 1, '物业办公室', NULL, NULL),
    ('dev_openid_committee', '张主任', '137****9876', 'committee', 4, 1, '1号楼1单元101', 89.00, '已认证');

-- 示例投票
INSERT INTO biz_vote (vote_no, title, type, threshold, status, require_level, description, options, total_area, total_count, participated_area, participated_count, results, creator, community_id, start_time, end_time)
VALUES
    ('V001', '关于更换物业服务公司的表决', 'double_three_quarter', 0.75, 'active', 4,
     '根据《民法典》第278条，经业委会提议，就更换现有物业服务公司进行表决。',
     '["同意更换", "不同意更换", "弃权"]',
     125000.00, 500, 68000.00, 320,
     '{"同意更换": {"count": 240, "area": 52000.00}, "不同意更换": {"count": 60, "area": 13000.00}, "弃权": {"count": 20, "area": 3000.00}}',
     '张主任', 1, '2026-03-20 09:00:00', '2026-04-20 18:00:00'),
    ('V002', '小区公共区域改造方案投票', 'double_half', 0.50, 'active', 3,
     '对小区中心花园改造方案进行投票。',
     '["方案A-儿童游乐场", "方案B-健身休闲区", "都不支持"]',
     125000.00, 500, 45000.00, 210,
     '{"方案A-儿童游乐场": {"count": 130, "area": 28000.00}, "方案B-健身休闲区": {"count": 60, "area": 13000.00}, "都不支持": {"count": 20, "area": 4000.00}}',
     '张主任', 1, '2026-04-01 08:00:00', '2026-04-15 20:00:00');

-- 示例工单
INSERT INTO biz_work_order (order_no, title, category, status, description, sla_start, staff_name, staff_phone, owner_name, owner_phone, building, community_id, owner_id)
VALUES
    ('W001', '3号楼2单元电梯异响', '电梯故障', 'processing', '3号楼2单元电梯运行时有异常响声', '2026-04-08 10:30:00', '王师傅', '138****5678', '赵先生', '139****1234', '3号楼2单元', 1, 1),
    ('W002', '地下车库B区漏水', '管道故障', 'accepted', '地下车库B区天花板漏水', '2026-04-09 08:15:00', '李师傅', '137****9876', '钱女士', '136****5678', '地下车库B区', 1, 1);

-- 示例财务
INSERT INTO biz_finance_record (finance_no, title, category, amount, type, date, description, vouchers, approved_by, status, community_id)
VALUES
    ('F001', '公共停车收益 - 2026年3月', '公共收益', 28500.00, 'income', '2026-03-31 00:00:00',
     '地下车库临时停车收入', '["invoice_f001_1.jpg", "invoice_f001_2.jpg"]', '["张某", "李某", "王某"]', 'published', 1),
    ('F002', '电梯维保服务费 - 2026年Q1', '维修支出', 36000.00, 'expense', '2026-03-25 00:00:00',
     '1-5号楼电梯季度维保费用', '["contract_f002.pdf", "invoice_f002.jpg"]', '["张某", "李某"]', 'published', 1);

-- 示例缴费
INSERT INTO biz_payment (payment_no, type, title, amount, area, unit_price, period, status, due_date, community_id, owner_id)
VALUES
    ('P001', 'property_fee', '2026年4月物业费', 375.00, 125.00, 2.50, '2026-04', 'unpaid', '2026-04-30', 1, 1),
    ('P002', 'property_fee', '2026年3月物业费', 375.00, 125.00, 2.50, '2026-03', 'paid', '2026-03-31', 1, 1);
