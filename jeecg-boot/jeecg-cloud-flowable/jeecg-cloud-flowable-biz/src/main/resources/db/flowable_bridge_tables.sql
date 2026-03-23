-- ============================================================
-- Flowable 桥接表 DDL 脚本
-- 数据库：MySQL 5.7+
-- 说明：用于关联 Flowable 流程引擎数据与业务模块数据
-- ============================================================

-- -----------------------------------------------------------
-- 1. flow_process_config（流程定义配置表）
-- 说明：记录每次流程部署的版本信息，管理流程定义的启用状态
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `flow_process_config` (
  `id`            VARCHAR(64)   NOT NULL COMMENT '流程定义ID（即 Flowable processDefinitionId）',
  `process_key`   VARCHAR(128)  NOT NULL COMMENT '流程定义 Key',
  `deployment_id` VARCHAR(64)   NOT NULL COMMENT '部署ID',
  `version`       INT           NOT NULL COMMENT '版本号',
  `is_latest`     TINYINT(1)    NOT NULL DEFAULT 1 COMMENT '是否为最新版本：0-否、1-是',
  `status`        TINYINT(1)    NOT NULL DEFAULT 1 COMMENT '是否启用：0-禁用、1-启用',
  `category_id`   VARCHAR(64)   DEFAULT NULL COMMENT '流程业务分类（字典值）',
  `description`   VARCHAR(512)  DEFAULT NULL COMMENT '流程描述',
  `create_by`     VARCHAR(50)   DEFAULT NULL COMMENT '创建人',
  `create_time`   TIMESTAMP     NULL DEFAULT NULL COMMENT '创建时间',
  `update_by`     VARCHAR(50)   DEFAULT NULL COMMENT '更新人',
  `update_time`   TIMESTAMP     NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `IDX_PROCESS_KEY` (`process_key`),
  KEY `IDX_LATEST` (`process_key`, `is_latest`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程定义配置表';

-- -----------------------------------------------------------
-- 2. flow_form_binding（流程表单绑定表）
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `flow_form_binding` (
  `id`              VARCHAR(36)   NOT NULL COMMENT '主键',
  `process_key`     VARCHAR(128)  NOT NULL COMMENT '流程定义 Key',
  `process_def_id`  VARCHAR(64)   DEFAULT NULL COMMENT '流程定义ID（冗余，精确关联版本）',
  `form_code`       VARCHAR(128)  NOT NULL COMMENT '业务表单编码',
  `table_name`      VARCHAR(128)  NOT NULL COMMENT '业务表名',
  `form_route`      VARCHAR(256)  DEFAULT NULL COMMENT '表单路由路径',
  `description`     VARCHAR(512)  DEFAULT NULL COMMENT '绑定说明',
  `create_by`       VARCHAR(50)   DEFAULT NULL COMMENT '创建人',
  `create_time`     TIMESTAMP     NULL DEFAULT NULL COMMENT '创建时间',
  `update_by`       VARCHAR(50)   DEFAULT NULL COMMENT '更新人',
  `update_time`     TIMESTAMP     NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_FORM_BINDING` (`process_key`, `form_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程表单绑定表';


-- -----------------------------------------------------------
-- 3. flow_business_instance（流程业务关联表）
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `flow_business_instance` (
  `id`                   VARCHAR(36)   NOT NULL COMMENT '主键',
  `process_instance_id`  VARCHAR(64)   DEFAULT NULL COMMENT 'Flowable 流程实例 ID（草稿状态时可为空）',
  `process_key`          VARCHAR(128)  NOT NULL COMMENT '流程定义 Key',
  `process_def_id`       VARCHAR(64)   DEFAULT NULL COMMENT '流程定义ID（记录发起时使用的版本）',
  `table_name`           VARCHAR(128)  NOT NULL COMMENT '业务表名',
  `business_key`         VARCHAR(64)   NOT NULL COMMENT '业务数据主键 ID',
  `initiator`            VARCHAR(50)   NOT NULL COMMENT '发起人用户名',
  `start_time`           TIMESTAMP     NULL DEFAULT NULL COMMENT '发起时间',
  `end_time`             TIMESTAMP     NULL DEFAULT NULL COMMENT '结束时间',
  `approval_status`      TINYINT       NOT NULL DEFAULT 0 COMMENT '审批结果状态：0-未提交审批、1-处理中、2-通过、3-驳回、4-撤回、5-删除',
  `process_status`       TINYINT       NOT NULL DEFAULT 0 COMMENT '流程状态：0-草稿、1-处理中、2-已结束、3-已撤回',
  `create_by`            VARCHAR(50)   DEFAULT NULL COMMENT '创建人',
  `create_time`          TIMESTAMP     NULL DEFAULT NULL COMMENT '创建时间',
  `update_by`            VARCHAR(50)   DEFAULT NULL COMMENT '更新人',
  `update_time`          TIMESTAMP     NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_PROCESS_INSTANCE` (`process_instance_id`),
  KEY `IDX_BIZ_INSTANCE` (`table_name`, `business_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程业务关联表';

-- -----------------------------------------------------------
-- 4. flow_node_config（审批节点配置表）
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `flow_node_config` (
  `id`              VARCHAR(36)   NOT NULL COMMENT '主键',
  `process_key`     VARCHAR(128)  NOT NULL COMMENT '流程定义 Key',
  `process_def_id`  VARCHAR(64)   DEFAULT NULL COMMENT '流程定义ID（精确关联版本）',
  `node_id`         VARCHAR(128)  NOT NULL COMMENT 'BPMN 节点 ID',
  `node_name`       VARCHAR(256)  DEFAULT NULL COMMENT '节点名称',
  `assignee_type`   VARCHAR(32)   NOT NULL COMMENT '审批人类型',
  `assignee_value`  VARCHAR(512)  DEFAULT NULL COMMENT '审批人值',
  `form_permission` TEXT          DEFAULT NULL COMMENT '表单字段权限 JSON',
  `create_by`       VARCHAR(50)   DEFAULT NULL COMMENT '创建人',
  `create_time`     TIMESTAMP     NULL DEFAULT NULL COMMENT '创建时间',
  `update_by`       VARCHAR(50)   DEFAULT NULL COMMENT '更新人',
  `update_time`     TIMESTAMP     NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_NODE_CONFIG` (`process_def_id`, `node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批节点配置表';