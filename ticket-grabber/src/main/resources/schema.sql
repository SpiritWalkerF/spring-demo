-- 初始化数据库脚本
-- H2 Database

-- 抢购任务表
CREATE TABLE IF NOT EXISTS grab_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '任务 ID',
    task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(20) NOT NULL COMMENT '任务类型：concert/train/product/movie/general',
    target_url VARCHAR(500) NOT NULL COMMENT '目标 URL',
    grab_time DATETIME COMMENT '抢购时间',
    config_params TEXT COMMENT '配置参数 JSON',
    status INT DEFAULT 0 COMMENT '状态：0-待启动，1-运行中，2-已暂停，3-已完成，4-失败，5-已取消',
    result_message TEXT COMMENT '执行结果',
    creator_id BIGINT COMMENT '创建人 ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
);

-- 购买人信息表
CREATE TABLE IF NOT EXISTS grab_buyer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '购买人 ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    id_type VARCHAR(20) COMMENT '证件类型：ID_CARD/PASSPORT/OTHER',
    id_number VARCHAR(50) COMMENT '证件号码',
    phone VARCHAR(20) COMMENT '手机号码',
    user_id BIGINT COMMENT '关联用户 ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
);

-- 支付账户表
CREATE TABLE IF NOT EXISTS grab_payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '支付账户 ID',
    payment_type VARCHAR(20) NOT NULL COMMENT '支付类型：ALIPAY/WECHAT/BANK',
    account VARCHAR(100) NOT NULL COMMENT '支付账号',
    password VARCHAR(500) NOT NULL COMMENT '支付密码 (加密存储)',
    user_id BIGINT COMMENT '关联用户 ID',
    is_default INT DEFAULT 0 COMMENT '是否默认：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
);

-- 创建索引
CREATE INDEX idx_grab_task_status ON grab_task(status);
CREATE INDEX idx_grab_task_grab_time ON grab_task(grab_time);
CREATE INDEX idx_grab_buyer_user_id ON grab_buyer(user_id);
CREATE INDEX idx_grab_payment_user_id ON grab_payment(user_id);

-- 插入示例数据
INSERT INTO grab_buyer (name, id_type, id_number, phone, user_id) VALUES
    ('张三', 'ID_CARD', '110101199001011234', '13800138001', 1),
    ('李四', 'ID_CARD', '110101199202022345', '13800138002', 1);
