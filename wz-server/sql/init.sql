-- ============================================================
-- 物资库存管理系统 - 数据库初始化脚本
-- 数据库: MySQL 8.0
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS wz_warehouse DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE wz_warehouse;

-- ============================================================
-- 1. 系统用户表
-- ============================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    role        VARCHAR(20)  NOT NULL DEFAULT 'operator' COMMENT '角色: admin管理员, operator操作员',
    avatar      VARCHAR(500) COMMENT '头像URL',
    phone       VARCHAR(20)  COMMENT '手机号',
    email       VARCHAR(100) COMMENT '邮箱',
    status      TINYINT      DEFAULT 1 COMMENT '状态: 1启用, 0禁用',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ============================================================
-- 2. 物资表
-- ============================================================
DROP TABLE IF EXISTS material;
CREATE TABLE material (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '物资ID',
    code        VARCHAR(50)  NOT NULL UNIQUE COMMENT '物资编号(如 WZ001)',
    name        VARCHAR(100) NOT NULL COMMENT '物资名称',
    specs       VARCHAR(100) COMMENT '规格型号',
    unit        VARCHAR(20)  NOT NULL COMMENT '计量单位',
    category    VARCHAR(50)  COMMENT '物资分类',
    photo       LONGTEXT     COMMENT '物资图片(base64)',
    stock       INT          DEFAULT 0 COMMENT '当前库存数量',
    min_stock   INT          DEFAULT 0 COMMENT '最低库存预警值',
    description TEXT         COMMENT '物资描述',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_code (code),
    INDEX idx_category (category),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物资信息表';

-- ============================================================
-- 3. 入库记录表
-- ============================================================
DROP TABLE IF EXISTS inbound_record;
CREATE TABLE inbound_record (
    id              BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '入库记录ID',
    material_id     BIGINT       NOT NULL COMMENT '物资ID',
    material_code   VARCHAR(50)  NOT NULL COMMENT '物资编号',
    material_name   VARCHAR(100) NOT NULL COMMENT '物资名称',
    quantity        INT          NOT NULL COMMENT '入库数量',
    supplier        VARCHAR(100) COMMENT '供应商',
    operator        VARCHAR(50)  COMMENT '操作人',
    remark          VARCHAR(500) COMMENT '备注',
    created_at      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    INDEX idx_material_id (material_id),
    INDEX idx_created_at (created_at),
    CONSTRAINT fk_inbound_material FOREIGN KEY (material_id) REFERENCES material(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库记录表';

-- ============================================================
-- 4. 出库记录表
-- ============================================================
DROP TABLE IF EXISTS outbound_record;
CREATE TABLE outbound_record (
    id              BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '出库记录ID',
    material_id     BIGINT       NOT NULL COMMENT '物资ID',
    material_code   VARCHAR(50)  NOT NULL COMMENT '物资编号',
    material_name   VARCHAR(100) NOT NULL COMMENT '物资名称',
    quantity        INT          NOT NULL COMMENT '出库数量',
    department      VARCHAR(100) COMMENT '领用部门',
    recipient       VARCHAR(50)  COMMENT '领用人',
    operator        VARCHAR(50)  COMMENT '操作人',
    remark          VARCHAR(500) COMMENT '备注',
    created_at      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '出库时间',
    INDEX idx_material_id (material_id),
    INDEX idx_created_at (created_at),
    INDEX idx_department (department),
    CONSTRAINT fk_outbound_material FOREIGN KEY (material_id) REFERENCES material(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库记录表';

-- ============================================================
-- 5. 种子数据说明
-- ============================================================
-- 应用启动时 DataInitializer 组件会自动检测并插入种子数据：
--   - 管理员: admin / admin123
--   - 操作员: operator / oper123
--   - 5种默认物资
-- 密码使用 BCrypt 加密，无需手动插入。
-- 如需手动初始化，请参考 DataInitializer.java 中的逻辑。
