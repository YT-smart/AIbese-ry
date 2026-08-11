-- AIbase 多产品平台模块（MySQL 8.x）
-- 导入顺序：ruoyi-vue-pro.sql -> quartz.sql -> 官方授权的 member/pay/ai SQL -> 本文件
-- tenant_id 表示客户/组织；app_id 表示同一租户下的 AI 产品，二者不要混用。

SET NAMES utf8mb4;

-- 将基础 SQL 的默认演示租户改为模板品牌，便于管理端直接登录。
UPDATE `system_tenant` SET `name` = 'AIbase' WHERE `id` = 1 AND `name` = '芋道源码';

CREATE TABLE IF NOT EXISTS `platform_app` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '应用编号',
  `app_key` varchar(64) NOT NULL COMMENT '稳定的公开应用标识',
  `name` varchar(128) NOT NULL COMMENT '应用名称',
  `pay_app_key` varchar(64) DEFAULT NULL COMMENT '芋道支付应用标识',
  `wallet_scope` tinyint NOT NULL DEFAULT 1 COMMENT '钱包范围：1应用独立 2租户共享',
  `unit_name` varchar(32) NOT NULL DEFAULT '点' COMMENT '前台展示的计费单位',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0启用 1停用',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  `active_app_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', `app_key`, NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_active_app_key` (`tenant_id`, `active_app_key`),
  KEY `idx_tenant_status` (`tenant_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AIbase 平台应用';

CREATE TABLE IF NOT EXISTS `platform_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '套餐编号',
  `app_id` bigint NOT NULL COMMENT '应用编号',
  `code` varchar(64) NOT NULL COMMENT '套餐编码',
  `name` varchar(128) NOT NULL COMMENT '套餐名称',
  `plan_type` varchar(20) NOT NULL COMMENT 'topup/subscription',
  `unit_amount` bigint NOT NULL DEFAULT 0 COMMENT '支付成功后赠送额度',
  `price` int NOT NULL COMMENT '售价，单位分',
  `original_price` int DEFAULT NULL COMMENT '划线价，单位分',
  `valid_days` int DEFAULT NULL COMMENT '订阅有效天数',
  `features` json DEFAULT NULL COMMENT '权益快照',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0上架 1下架',
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  `active_code` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', `code`, NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_app_active_code` (`tenant_id`, `app_id`, `active_code`),
  KEY `idx_app_status_sort` (`app_id`, `status`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AIbase 产品套餐';

CREATE TABLE IF NOT EXISTS `platform_app_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `app_id` bigint NOT NULL COMMENT '应用编号',
  `user_id` bigint NOT NULL COMMENT 'member_user 编号',
  `register_channel` varchar(32) DEFAULT NULL COMMENT '首次进入渠道',
  `last_active_time` datetime DEFAULT NULL COMMENT '最近活跃时间',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0正常 1停用',
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  `active_user_id` bigint GENERATED ALWAYS AS (IF(`deleted` = b'0', `user_id`, NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_app_active_user` (`tenant_id`, `app_id`, `active_user_id`),
  KEY `idx_app_active` (`app_id`, `last_active_time`), KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AIbase 产品用户归属';

CREATE TABLE IF NOT EXISTS `platform_wallet_account` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT 'member_user 编号',
  `scope_app_id` bigint NOT NULL COMMENT '0为租户共享钱包，否则为应用编号',
  `balance` bigint NOT NULL DEFAULT 0 COMMENT '可用额度',
  `total_granted` bigint NOT NULL DEFAULT 0 COMMENT '累计发放',
  `total_used` bigint NOT NULL DEFAULT 0 COMMENT '累计净消耗',
  `version` int NOT NULL DEFAULT 0 COMMENT '版本号',
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  `active_scope_app_id` bigint GENERATED ALWAYS AS (IF(`deleted` = b'0', `scope_app_id`, NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_user_scope` (`tenant_id`, `user_id`, `active_scope_app_id`),
  KEY `idx_scope_balance` (`scope_app_id`, `balance`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AIbase 钱包账户';

CREATE TABLE IF NOT EXISTS `platform_wallet_ledger` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `account_id` bigint NOT NULL COMMENT '账户编号',
  `user_id` bigint NOT NULL COMMENT '会员用户编号',
  `app_id` bigint NOT NULL COMMENT '实际发生业务的应用编号',
  `change_amount` bigint NOT NULL COMMENT '正数入账，负数扣减',
  `balance_after` bigint NOT NULL COMMENT '变更后余额',
  `biz_type` varchar(32) NOT NULL COMMENT 'plan_grant/usage_reserve/usage_refund/admin_adjust',
  `biz_id` varchar(128) NOT NULL COMMENT '业务编号',
  `idempotency_key` varchar(200) NOT NULL COMMENT '全租户唯一幂等键',
  `remark` varchar(500) DEFAULT NULL,
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_idempotency` (`tenant_id`, `idempotency_key`),
  KEY `idx_account_id` (`account_id`, `id`), KEY `idx_app_user` (`app_id`, `user_id`, `id`),
  KEY `idx_biz` (`biz_type`, `biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AIbase 不可变钱包流水';

CREATE TABLE IF NOT EXISTS `platform_usage_event` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL, `app_id` bigint NOT NULL, `account_id` bigint NOT NULL,
  `scene_code` varchar(64) NOT NULL COMMENT '业务场景',
  `idempotency_key` varchar(128) NOT NULL COMMENT '调用方幂等键',
  `cost_units` bigint NOT NULL COMMENT '预扣额度',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0预扣 10确认 20取消退回',
  `ai_model_id` bigint DEFAULT NULL COMMENT '芋道 AI 模型编号',
  `provider` varchar(64) DEFAULT NULL, `request_id` varchar(128) DEFAULT NULL,
  `input_tokens` int DEFAULT NULL, `output_tokens` int DEFAULT NULL,
  `error_message` varchar(500) DEFAULT NULL, `metadata` json DEFAULT NULL,
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_app_user_key` (`tenant_id`, `app_id`, `user_id`, `idempotency_key`),
  KEY `idx_app_scene_time` (`app_id`, `scene_code`, `create_time`), KEY `idx_status_time` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AIbase AI 用量事件';

CREATE TABLE IF NOT EXISTS `platform_model_route` (
  `id` bigint NOT NULL AUTO_INCREMENT, `app_id` bigint NOT NULL,
  `scene_code` varchar(64) NOT NULL COMMENT '场景编码',
  `primary_model_id` bigint NOT NULL COMMENT 'ai_model 编号',
  `fallback_model_ids` json DEFAULT NULL COMMENT '降级模型编号数组',
  `unit_cost` bigint NOT NULL DEFAULT 1 COMMENT '一次调用默认预扣额度',
  `system_prompt` text DEFAULT NULL COMMENT '场景系统提示词',
  `status` tinyint NOT NULL DEFAULT 0, `remark` varchar(500) DEFAULT NULL,
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  `active_scene_code` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b'0', `scene_code`, NULL)) STORED,
  PRIMARY KEY (`id`), UNIQUE KEY `uk_tenant_app_scene` (`tenant_id`, `app_id`, `active_scene_code`),
  KEY `idx_app_status` (`app_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AIbase 模型路由';

CREATE TABLE IF NOT EXISTS `platform_order` (
  `id` bigint NOT NULL AUTO_INCREMENT, `order_no` varchar(64) NOT NULL,
  `app_id` bigint NOT NULL, `user_id` bigint NOT NULL, `plan_id` bigint NOT NULL,
  `plan_snapshot` json NOT NULL COMMENT '下单时套餐快照', `pay_order_id` bigint DEFAULT NULL,
  `pay_amount` int NOT NULL COMMENT '实付金额，单位分',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待支付 10已支付 20关闭 30退款',
  `pay_time` datetime DEFAULT NULL, `close_time` datetime DEFAULT NULL,
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`), UNIQUE KEY `uk_tenant_order_no` (`tenant_id`, `order_no`),
  KEY `idx_user_app_time` (`user_id`, `app_id`, `create_time`), KEY `idx_pay_order` (`pay_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AIbase 套餐订单';

CREATE TABLE IF NOT EXISTS `platform_subscription` (
  `id` bigint NOT NULL AUTO_INCREMENT, `app_id` bigint NOT NULL, `user_id` bigint NOT NULL,
  `plan_id` bigint NOT NULL, `source_order_id` bigint NOT NULL,
  `start_time` datetime NOT NULL, `end_time` datetime NOT NULL,
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0生效 10过期 20取消',
  `feature_snapshot` json DEFAULT NULL,
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`), KEY `idx_app_user_status_end` (`app_id`, `user_id`, `status`, `end_time`),
  KEY `idx_source_order` (`source_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AIbase 用户订阅';

-- 管理后台菜单。固定使用 7000 段，避免与上游当前 1-6734 菜单编号冲突。
INSERT IGNORE INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`deleted`)
VALUES
(7000,'AI 产品平台','',1,5,0,'/platform','ep:grid',NULL,NULL,0,b'1',b'1',b'1','admin',b'0'),
(7001,'应用管理','platform:app:query',2,1,7000,'app','ep:connection','platform/app/index','PlatformApp',0,b'1',b'1',b'1','admin',b'0'),
(7002,'套餐管理','platform:plan:query',2,2,7000,'plan','ep:goods','platform/plan/index','PlatformPlan',0,b'1',b'1',b'1','admin',b'0'),
(7003,'产品用户','platform:app-user:query',2,3,7000,'app-user','ep:user','platform/app-user/index','PlatformAppUser',0,b'1',b'1',b'1','admin',b'0'),
(7004,'钱包与流水','platform:wallet:query',2,4,7000,'wallet','ep:wallet','platform/wallet/index','PlatformWallet',0,b'1',b'1',b'1','admin',b'0'),
(7005,'AI 用量','platform:usage:query',2,5,7000,'usage','ep:data-analysis','platform/usage/index','PlatformUsage',0,b'1',b'1',b'1','admin',b'0'),
(7006,'套餐订单','platform:order:query',2,6,7000,'order','ep:list','platform/order/index','PlatformOrder',0,b'1',b'1',b'1','admin',b'0'),
(7007,'模型路由','platform:model-route:query',2,7,7000,'model-route','ep:share','platform/model-route/index','PlatformModelRoute',0,b'1',b'1',b'1','admin',b'0'),
(7010,'应用新增','platform:app:create',3,1,7001,'','#','',NULL,0,b'1',b'1',b'1','admin',b'0'),
(7011,'应用修改','platform:app:update',3,2,7001,'','#','',NULL,0,b'1',b'1',b'1','admin',b'0'),
(7012,'应用删除','platform:app:delete',3,3,7001,'','#','',NULL,0,b'1',b'1',b'1','admin',b'0'),
(7020,'套餐新增','platform:plan:create',3,1,7002,'','#','',NULL,0,b'1',b'1',b'1','admin',b'0'),
(7021,'套餐修改','platform:plan:update',3,2,7002,'','#','',NULL,0,b'1',b'1',b'1','admin',b'0'),
(7022,'套餐删除','platform:plan:delete',3,3,7002,'','#','',NULL,0,b'1',b'1',b'1','admin',b'0'),
(7040,'钱包调整','platform:wallet:adjust',3,1,7004,'','#','',NULL,0,b'1',b'1',b'1','admin',b'0'),
(7070,'路由新增','platform:model-route:create',3,1,7007,'','#','',NULL,0,b'1',b'1',b'1','admin',b'0'),
(7071,'路由修改','platform:model-route:update',3,2,7007,'','#','',NULL,0,b'1',b'1',b'1','admin',b'0'),
(7072,'路由删除','platform:model-route:delete',3,3,7007,'','#','',NULL,0,b'1',b'1',b'1','admin',b'0');
