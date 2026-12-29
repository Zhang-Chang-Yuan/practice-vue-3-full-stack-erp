-- ERP 练习库建表脚本（MySQL 8.0）
-- 说明：本脚本由 docker-entrypoint-initdb.d 自动执行，也可手动 source
CREATE DATABASE IF NOT EXISTS erp_practice DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE erp_practice;

DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username  VARCHAR(30)  NOT NULL COMMENT '登录账号',
  password  VARCHAR(60)  NOT NULL COMMENT '密码（练习环境明文）',
  nickname  VARCHAR(30)  NOT NULL COMMENT '昵称',
  role      VARCHAR(20)  NOT NULL COMMENT '角色：admin/sales/finance/planner',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='系统用户';

DROP TABLE IF EXISTS md_customer;
CREATE TABLE md_customer (
  id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  code         VARCHAR(20)   NOT NULL COMMENT '客户编码',
  name         VARCHAR(60)   NOT NULL COMMENT '客户名称',
  industry     VARCHAR(20)   NOT NULL COMMENT '所属行业',
  contact      VARCHAR(20)   NOT NULL COMMENT '联系人',
  phone        VARCHAR(20)   NOT NULL COMMENT '联系电话',
  credit_limit DECIMAL(14,2) NOT NULL COMMENT '信用额度（元）',
  salesman     VARCHAR(20)   NOT NULL COMMENT '所属业务员',
  status       TINYINT       NOT NULL DEFAULT 1 COMMENT '1 合作中 / 0 已停用',
  create_date  DATE          NOT NULL COMMENT '建档日期',
  PRIMARY KEY (id),
  UNIQUE KEY uk_code (code)
) ENGINE=InnoDB COMMENT='客户主数据';

DROP TABLE IF EXISTS md_material;
CREATE TABLE md_material (
  id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  code         VARCHAR(20)   NOT NULL COMMENT '物料编码',
  name         VARCHAR(60)   NOT NULL COMMENT '物料名称',
  category     VARCHAR(20)   NOT NULL COMMENT '物料分类',
  unit         VARCHAR(10)   NOT NULL COMMENT '单位',
  price        DECIMAL(12,2) NOT NULL COMMENT '标准售价（元）',
  safety_stock INT           NOT NULL COMMENT '安全库存',
  PRIMARY KEY (id),
  UNIQUE KEY uk_code (code)
) ENGINE=InnoDB COMMENT='物料主数据';

DROP TABLE IF EXISTS sd_sales_order;
CREATE TABLE sd_sales_order (
  id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no     VARCHAR(30)   NOT NULL COMMENT '订单号',
  customer_id  BIGINT        NOT NULL COMMENT '客户 ID',
  order_date   DATE          NOT NULL COMMENT '下单日期',
  status       VARCHAR(10)   NOT NULL COMMENT '待审核/已审核/部分发货/已完成/已取消',
  currency     VARCHAR(8)    NOT NULL DEFAULT 'CNY' COMMENT '币种',
  total_amount DECIMAL(14,2) NOT NULL COMMENT '订单金额（元）',
  salesman     VARCHAR(20)   NOT NULL COMMENT '业务员',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_customer (customer_id),
  KEY idx_order_date (order_date)
) ENGINE=InnoDB COMMENT='销售订单';

DROP TABLE IF EXISTS sd_sales_order_item;
CREATE TABLE sd_sales_order_item (
  id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_id    BIGINT        NOT NULL COMMENT '订单 ID',
  material_id BIGINT        NOT NULL COMMENT '物料 ID',
  qty         DECIMAL(12,2) NOT NULL COMMENT '数量',
  price       DECIMAL(12,2) NOT NULL COMMENT '单价（元）',
  amount      DECIMAL(14,2) NOT NULL COMMENT '行金额（元）',
  PRIMARY KEY (id),
  KEY idx_order (order_id)
) ENGINE=InnoDB COMMENT='销售订单行';

DROP TABLE IF EXISTS mf_work_order;
CREATE TABLE mf_work_order (
  id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no    VARCHAR(30) NOT NULL COMMENT '工单号',
  material_id BIGINT      NOT NULL COMMENT '产出物料 ID',
  plan_qty    INT         NOT NULL COMMENT '计划数量',
  done_qty    INT         NOT NULL DEFAULT 0 COMMENT '已完工数量',
  workshop    VARCHAR(20) NOT NULL COMMENT '车间',
  status      VARCHAR(10) NOT NULL COMMENT '待开工/生产中/已完工/已关闭',
  plan_start  DATE        NOT NULL COMMENT '计划开工日',
  plan_end    DATE        NOT NULL COMMENT '计划完工日',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no)
) ENGINE=InnoDB COMMENT='生产工单';

DROP TABLE IF EXISTS fi_ar_invoice;
CREATE TABLE fi_ar_invoice (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  invoice_no      VARCHAR(30)   NOT NULL COMMENT '发票号',
  customer_id     BIGINT        NOT NULL COMMENT '客户 ID',
  invoice_date    DATE          NOT NULL COMMENT '开票日期',
  due_date        DATE          NOT NULL COMMENT '到期日',
  amount          DECIMAL(14,2) NOT NULL COMMENT '应收金额（元）',
  received_amount DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '已收金额（元）',
  PRIMARY KEY (id),
  UNIQUE KEY uk_invoice_no (invoice_no),
  KEY idx_customer (customer_id)
) ENGINE=InnoDB COMMENT='应收发票';
