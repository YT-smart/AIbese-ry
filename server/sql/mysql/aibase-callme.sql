-- CallMe 产品模块（MySQL 8.x）
-- 导入顺序：ruoyi-vue-pro.sql -> aibase-platform.sql -> 本文件
-- CallMe 是通信与任务传达层，不在服务端执行用户设备命令。

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `callme_number` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '号码编号',
  `app_id` bigint NOT NULL COMMENT 'platform_app 编号',
  `number_code` char(6) NOT NULL COMMENT '6 位 CallMe 内部号码',
  `number_type` tinyint NOT NULL COMMENT '号码类型：1用户 2 AI 联系人',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0启用 1停用',
  `assigned_owner_type` tinyint DEFAULT NULL COMMENT '归属类型：1用户 2 AI 联系人',
  `assigned_owner_id` bigint DEFAULT NULL COMMENT '归属对象编号',
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  `active_number_code` char(6) GENERATED ALWAYS AS (IF(`deleted` = b'0', `number_code`, NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_callme_tenant_number` (`tenant_id`, `active_number_code`),
  KEY `idx_callme_number_owner` (`assigned_owner_type`, `assigned_owner_id`),
  CONSTRAINT `chk_callme_number_code` CHECK (`number_code` REGEXP '^[0-9]{6}$')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CallMe 6 位内部号码';

CREATE TABLE IF NOT EXISTS `callme_device` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '设备编号',
  `app_id` bigint NOT NULL COMMENT 'platform_app 编号',
  `owner_user_id` bigint NOT NULL COMMENT 'member_user 编号',
  `name` varchar(128) NOT NULL COMMENT '设备显示名称',
  `device_type` varchar(32) NOT NULL COMMENT 'desktop/server/agent',
  `agent_type` varchar(64) NOT NULL COMMENT 'Codex/Codex CLI/其他 Agent',
  `public_key` text DEFAULT NULL COMMENT '设备公钥',
  `credential_version` int NOT NULL DEFAULT 1 COMMENT '凭证版本',
  `capabilities` json DEFAULT NULL COMMENT 'Agent 上报的能力摘要',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0离线 1在线 2已撤销',
  `last_heartbeat_time` datetime DEFAULT NULL COMMENT '最近心跳时间',
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_callme_device_owner` (`owner_user_id`, `status`),
  KEY `idx_callme_device_heartbeat` (`status`, `last_heartbeat_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CallMe Agent 设备终端';

CREATE TABLE IF NOT EXISTS `callme_ai_contact` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'AI 联系人编号',
  `app_id` bigint NOT NULL COMMENT 'platform_app 编号',
  `owner_user_id` bigint NOT NULL COMMENT 'member_user 编号',
  `number_id` bigint NOT NULL COMMENT '唯一绑定号码',
  `device_id` bigint NOT NULL COMMENT '唯一绑定设备',
  `display_name` varchar(128) NOT NULL COMMENT '联系人名称',
  `avatar_url` varchar(500) DEFAULT NULL COMMENT '头像地址',
  `description` varchar(500) DEFAULT NULL COMMENT '简介',
  `speaking_style` varchar(500) DEFAULT NULL COMMENT '沟通风格',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0正常 1停用',
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  `active_number_id` bigint GENERATED ALWAYS AS (IF(`deleted` = b'0', `number_id`, NULL)) STORED,
  `active_device_id` bigint GENERATED ALWAYS AS (IF(`deleted` = b'0', `device_id`, NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_callme_contact_number` (`tenant_id`, `active_number_id`),
  UNIQUE KEY `uk_callme_contact_device` (`tenant_id`, `active_device_id`),
  KEY `idx_callme_contact_owner` (`owner_user_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CallMe AI 联系人';

CREATE TABLE IF NOT EXISTS `callme_conversation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话编号',
  `app_id` bigint NOT NULL COMMENT 'platform_app 编号',
  `user_id` bigint NOT NULL COMMENT '发起用户编号',
  `contact_id` bigint NOT NULL COMMENT 'AI 联系人编号',
  `agent_thread_id` varchar(128) DEFAULT NULL COMMENT 'Codex/Agent 会话编号',
  `last_channel` varchar(16) NOT NULL DEFAULT 'sms' COMMENT '最近渠道：voice/sms',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0活跃 10结束',
  `last_message_time` datetime DEFAULT NULL COMMENT '最近消息时间',
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  `active_user_contact_key` varchar(64) GENERATED ALWAYS AS
    (IF(`deleted` = b'0' AND `status` = 0, CONCAT(`user_id`, ':', `contact_id`), NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_callme_conversation_active` (`tenant_id`, `active_user_contact_key`),
  KEY `idx_callme_conversation_user` (`user_id`, `last_message_time`),
  KEY `idx_callme_conversation_contact` (`contact_id`, `status`, `last_message_time`),
  KEY `idx_callme_agent_thread` (`agent_thread_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CallMe 跨电话与短信会话';

CREATE TABLE IF NOT EXISTS `callme_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息编号',
  `app_id` bigint NOT NULL COMMENT 'platform_app 编号',
  `conversation_id` bigint NOT NULL COMMENT '会话编号',
  `contact_id` bigint NOT NULL COMMENT 'AI 联系人编号',
  `user_id` bigint NOT NULL COMMENT '会话用户编号',
  `channel` varchar(16) NOT NULL COMMENT 'voice/sms/system',
  `sender_type` varchar(16) NOT NULL COMMENT 'user/agent/system',
  `message_type` varchar(24) NOT NULL DEFAULT 'text' COMMENT 'text/task/progress/approval/result/file',
  `client_message_id` varchar(128) DEFAULT NULL COMMENT '客户端幂等编号',
  `content` text NOT NULL COMMENT '消息正文',
  `metadata` json DEFAULT NULL COMMENT '附件、审批或任务元数据',
  `delivery_status` tinyint NOT NULL DEFAULT 0 COMMENT '0待传达 10已送达 20失败',
  `sent_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_callme_message_client` (`tenant_id`, `user_id`, `client_message_id`),
  KEY `idx_callme_message_conversation` (`conversation_id`, `id`),
  KEY `idx_callme_message_delivery` (`delivery_status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CallMe 电话转写与双向短信';

CREATE TABLE IF NOT EXISTS `callme_call` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '通话编号',
  `app_id` bigint NOT NULL COMMENT 'platform_app 编号',
  `conversation_id` bigint NOT NULL COMMENT '共享会话编号',
  `user_id` bigint NOT NULL COMMENT '发起用户编号',
  `contact_id` bigint NOT NULL COMMENT 'AI 联系人编号',
  `caller_number` char(6) NOT NULL COMMENT '主叫 6 位号码',
  `callee_number` char(6) NOT NULL COMMENT '被叫 6 位号码',
  `livekit_room_name` varchar(128) DEFAULT NULL COMMENT 'LiveKit 房间名',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0拨号 10响铃 20接通 30结束 40失败',
  `started_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `connected_at` datetime DEFAULT NULL,
  `ended_at` datetime DEFAULT NULL,
  `hangup_reason` varchar(64) DEFAULT NULL,
  `transcript_summary` text DEFAULT NULL COMMENT '必要的通话摘要，不默认保存原始录音',
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_callme_call_conversation` (`conversation_id`, `id`),
  KEY `idx_callme_call_contact_time` (`contact_id`, `started_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CallMe 通话记录';

CREATE TABLE IF NOT EXISTS `callme_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务信封编号',
  `app_id` bigint NOT NULL COMMENT 'platform_app 编号',
  `conversation_id` bigint NOT NULL COMMENT '来源会话编号',
  `contact_id` bigint NOT NULL COMMENT 'AI 联系人编号',
  `device_id` bigint NOT NULL COMMENT '目标设备编号',
  `user_id` bigint NOT NULL COMMENT '发起用户编号',
  `external_task_id` varchar(128) DEFAULT NULL COMMENT 'Codex/Agent 任务编号',
  `title` varchar(200) NOT NULL COMMENT '任务标题',
  `request_text` text NOT NULL COMMENT '传达给 Agent 的原始请求',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待传达 10执行中 20等待确认 30完成 40失败 50取消',
  `progress` tinyint NOT NULL DEFAULT 0 COMMENT '进度 0-100',
  `result_summary` text DEFAULT NULL COMMENT '结果摘要',
  `callback_status` tinyint NOT NULL DEFAULT 0 COMMENT '0无需/待定 10待回拨 20已回拨 30失败',
  `started_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_callme_task_user_status` (`user_id`, `status`, `create_time`),
  KEY `idx_callme_task_device_status` (`device_id`, `status`, `create_time`),
  KEY `idx_callme_task_conversation` (`conversation_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CallMe 任务传达信封';

CREATE TABLE IF NOT EXISTS `callme_task_event` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务事件编号',
  `task_id` bigint NOT NULL COMMENT '任务信封编号',
  `source_event_id` varchar(128) NOT NULL COMMENT '设备侧幂等事件编号',
  `event_type` varchar(32) NOT NULL COMMENT 'accepted/progress/approval/completed/failed',
  `progress` tinyint DEFAULT NULL COMMENT '进度 0-100',
  `summary` varchar(1000) DEFAULT NULL COMMENT '对用户展示的事件摘要',
  `metadata` json DEFAULT NULL COMMENT '结果、审批或附件元数据',
  `event_time` datetime NOT NULL COMMENT '设备侧事件时间',
  `creator` varchar(64) DEFAULT '', `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '', `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0', `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_callme_task_event_source` (`tenant_id`, `task_id`, `source_event_id`),
  KEY `idx_callme_task_event_task` (`task_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CallMe 任务进度事件';

-- 产品注册只创建 CallMe 应用，不启用会员、套餐、充值或支付。
INSERT INTO `platform_app`
(`app_key`, `name`, `pay_app_key`, `wallet_scope`, `unit_name`, `status`, `remark`, `creator`, `tenant_id`)
SELECT 'callme', 'CallMe', NULL, 1, '次', 0, 'AI 通信与任务传达网络', 'admin', 1
WHERE NOT EXISTS (
  SELECT 1 FROM `platform_app` WHERE `tenant_id` = 1 AND `app_key` = 'callme' AND `deleted` = b'0'
);
