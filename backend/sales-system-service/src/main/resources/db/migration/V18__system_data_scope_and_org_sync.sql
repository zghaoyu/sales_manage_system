-- 系统管理：细粒度数据权限、用户多部门身份、飞书组织同步任务。

CREATE TABLE IF NOT EXISTS `sys_role_data_scope` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
  `scope_type` VARCHAR(64) NOT NULL COMMENT '范围类型：SELF/SELF_AND_SUBORDINATE/DEPT/DEPT_AND_CHILDREN/CUSTOM_DEPT/CUSTOM_USER/ALL',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID',
  `include_children` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否包含下级部门',
  `user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '指定用户ID',
  `enabled` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否启用',
  `create_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人用户ID',
  `update_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '最后修改人用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `version` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `is_deleted` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除：0=未删，1=已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_scope_target` (`role_id`, `scope_type`, `dept_id`, `user_id`),
  KEY `idx_role_enabled` (`role_id`, `enabled`, `is_deleted`),
  KEY `idx_scope_dept` (`scope_type`, `dept_id`),
  KEY `idx_scope_user` (`scope_type`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色细粒度数据权限表';

CREATE TABLE IF NOT EXISTS `sys_user_data_scope` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '被配置数据权限的用户ID',
  `owner_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '兼容旧接口：被配置数据权限的用户ID',
  `scope_type` VARCHAR(64) NOT NULL COMMENT '范围类型',
  `legacy_scope_type` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '兼容旧接口：1=部门，2=用户',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '指定部门ID',
  `include_children` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否包含下级部门',
  `target_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '指定可见用户ID',
  `legacy_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '兼容旧接口：指定可见用户ID',
  `enabled` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否启用',
  `remark` VARCHAR(512) NULL COMMENT '备注',
  `create_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人用户ID',
  `update_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '最后修改人用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `version` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `is_deleted` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除：0=未删，1=已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_scope_target` (`user_id`, `scope_type`, `dept_id`, `target_user_id`),
  KEY `idx_owner_user_id` (`owner_user_id`),
  KEY `idx_user_enabled` (`user_id`, `enabled`, `is_deleted`),
  KEY `idx_scope_dept` (`scope_type`, `dept_id`),
  KEY `idx_scope_user` (`scope_type`, `target_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='人员额外数据权限表';

DROP PROCEDURE IF EXISTS `sp_v18_upgrade_user_data_scope`;
DELIMITER $$
CREATE PROCEDURE `sp_v18_upgrade_user_data_scope`()
BEGIN
  IF EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_user_data_scope'
      AND column_name = 'user_id'
  ) AND NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_user_data_scope'
      AND column_name = 'legacy_user_id'
  ) THEN
    ALTER TABLE `sys_user_data_scope`
      CHANGE COLUMN `user_id` `legacy_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '兼容旧接口：指定可见用户ID';
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_user_data_scope'
      AND column_name = 'user_id'
  ) THEN
    ALTER TABLE `sys_user_data_scope`
      ADD COLUMN `user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '被配置数据权限的用户ID' AFTER `id`;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_user_data_scope'
      AND column_name = 'legacy_scope_type'
  ) THEN
    ALTER TABLE `sys_user_data_scope`
      ADD COLUMN `legacy_scope_type` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '兼容旧接口：1=部门，2=用户' AFTER `scope_type`;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_user_data_scope'
      AND column_name = 'include_children'
  ) THEN
    ALTER TABLE `sys_user_data_scope`
      ADD COLUMN `include_children` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否包含下级部门' AFTER `dept_id`;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_user_data_scope'
      AND column_name = 'target_user_id'
  ) THEN
    ALTER TABLE `sys_user_data_scope`
      ADD COLUMN `target_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '指定可见用户ID' AFTER `include_children`;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_user_data_scope'
      AND column_name = 'enabled'
  ) THEN
    ALTER TABLE `sys_user_data_scope`
      ADD COLUMN `enabled` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否启用' AFTER `legacy_user_id`;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_user_data_scope'
      AND column_name = 'remark'
  ) THEN
    ALTER TABLE `sys_user_data_scope`
      ADD COLUMN `remark` VARCHAR(512) NULL COMMENT '备注' AFTER `enabled`;
  END IF;

  UPDATE `sys_user_data_scope`
  SET `legacy_scope_type` = CASE
      WHEN `scope_type` REGEXP '^[0-9]+$' THEN CAST(`scope_type` AS UNSIGNED)
      WHEN `scope_type` = 'CUSTOM_DEPT' THEN 1
      WHEN `scope_type` = 'CUSTOM_USER' THEN 2
      ELSE `legacy_scope_type`
    END,
    `target_user_id` = CASE WHEN `target_user_id` = 0 THEN `legacy_user_id` ELSE `target_user_id` END,
    `user_id` = CASE WHEN `user_id` = 0 THEN `owner_user_id` ELSE `user_id` END;

  ALTER TABLE `sys_user_data_scope`
    MODIFY COLUMN `scope_type` VARCHAR(64) NOT NULL COMMENT '范围类型';

  UPDATE `sys_user_data_scope`
  SET `scope_type` = CASE
      WHEN `scope_type` = '1' THEN 'CUSTOM_DEPT'
      WHEN `scope_type` = '2' THEN 'CUSTOM_USER'
      ELSE `scope_type`
    END,
    `include_children` = CASE WHEN `scope_type` IN ('CUSTOM_DEPT','DEPT_AND_CHILDREN') THEN 1 ELSE `include_children` END;
END$$
DELIMITER ;
CALL `sp_v18_upgrade_user_data_scope`();
DROP PROCEDURE IF EXISTS `sp_v18_upgrade_user_data_scope`;

CREATE TABLE IF NOT EXISTS `sys_user_dept` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `dept_id` BIGINT UNSIGNED NOT NULL COMMENT '部门ID',
  `is_primary` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否主部门',
  `is_leader` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否负责人',
  `position_name` VARCHAR(128) NULL COMMENT '岗位名称',
  `role_tag` VARCHAR(64) NULL COMMENT '身份标签',
  `enabled` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否启用',
  `create_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人用户ID',
  `update_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '最后修改人用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `version` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `is_deleted` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除：0=未删，1=已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_dept_role` (`user_id`, `dept_id`, `role_tag`),
  KEY `idx_dept_enabled` (`dept_id`, `enabled`, `is_deleted`),
  KEY `idx_user_enabled` (`user_id`, `enabled`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户多部门多岗位关系表';

CREATE TABLE IF NOT EXISTS `sys_sync_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_no` VARCHAR(64) NOT NULL COMMENT '任务编号',
  `task_type` VARCHAR(64) NOT NULL COMMENT '任务类型',
  `task_status` VARCHAR(32) NOT NULL COMMENT 'PENDING/RUNNING/SUCCESS/FAILED',
  `total_dept_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '总部门数',
  `synced_dept_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '已同步部门数',
  `total_user_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '总人员数',
  `synced_user_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '已同步人员数',
  `failed_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '失败数量',
  `current_status` VARCHAR(512) NULL COMMENT '当前状态',
  `failure_reason` TEXT NULL COMMENT '失败原因',
  `start_time` DATETIME NULL COMMENT '开始时间',
  `end_time` DATETIME NULL COMMENT '结束时间',
  `create_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人用户ID',
  `update_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '最后修改人用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `version` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `is_deleted` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除：0=未删，1=已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_task_type_status` (`task_type`, `task_status`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统同步任务表';

DROP PROCEDURE IF EXISTS `sp_v18_upgrade_sys_dept`;
DELIMITER $$
CREATE PROCEDURE `sp_v18_upgrade_sys_dept`()
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_dept'
      AND column_name = 'source_type'
  ) THEN
    ALTER TABLE `sys_dept`
      ADD COLUMN `source_type` VARCHAR(32) NOT NULL DEFAULT 'SEED' COMMENT '来源：SEED/FEISHU/HR' AFTER `dept_status`;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_dept'
      AND column_name = 'parent_feishu_dept_id'
  ) THEN
    ALTER TABLE `sys_dept`
      ADD COLUMN `parent_feishu_dept_id` VARCHAR(128) NULL COMMENT '飞书父部门ID' AFTER `feishu_dept_id`;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_dept'
      AND column_name = 'sync_status'
  ) THEN
    ALTER TABLE `sys_dept`
      ADD COLUMN `sync_status` VARCHAR(32) NOT NULL DEFAULT 'SYNCED' COMMENT '同步状态：SYNCED/DISABLED/FAILED' AFTER `hr_dept_id`;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'sys_dept'
      AND column_name = 'last_sync_time'
  ) THEN
    ALTER TABLE `sys_dept`
      ADD COLUMN `last_sync_time` DATETIME NULL COMMENT '最后同步时间' AFTER `sync_status`;
  END IF;
END$$
DELIMITER ;
CALL `sp_v18_upgrade_sys_dept`();
DROP PROCEDURE IF EXISTS `sp_v18_upgrade_sys_dept`;

INSERT INTO `sys_role` (`role_code`, `role_name`, `role_type`, `data_scope`, `role_status`, `remark`)
VALUES
('ROLE_PROXY_OFFICE_MANAGER', '代管办事处经理', 3, 2, 1, '代管办事处经理权限，等同办事处经理数据范围')
ON DUPLICATE KEY UPDATE
  `role_name` = VALUES(`role_name`),
  `role_type` = VALUES(`role_type`),
  `data_scope` = VALUES(`data_scope`),
  `role_status` = VALUES(`role_status`),
  `remark` = VALUES(`remark`),
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_role_data_scope` (`role_id`, `scope_type`, `dept_id`, `include_children`, `user_id`, `enabled`)
SELECT r.id, seed.scope_type, 0, seed.include_children, 0, 1
FROM `sys_role` r
JOIN (
  SELECT 'ROLE_ADMIN' role_code, 'ALL' scope_type, 0 include_children
  UNION ALL SELECT 'ROLE_SALES_MANAGEMENT', 'ALL', 0
  UNION ALL SELECT 'ROLE_MARKETING_MANAGER', 'ALL', 0
  UNION ALL SELECT 'ROLE_DIVISION_DIRECTOR', 'DEPT_AND_CHILDREN', 1
  UNION ALL SELECT 'ROLE_OFFICE_MANAGER', 'DEPT_AND_CHILDREN', 1
  UNION ALL SELECT 'ROLE_PROXY_OFFICE_MANAGER', 'DEPT_AND_CHILDREN', 1
  UNION ALL SELECT 'ROLE_SALES_DIRECTOR', 'SELF', 0
) seed ON seed.role_code = r.role_code
WHERE r.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `include_children` = VALUES(`include_children`),
  `enabled` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_user_dept` (`user_id`, `dept_id`, `is_primary`, `is_leader`, `position_name`, `role_tag`, `enabled`)
SELECT u.id, u.dept_id, 1, if(u.manager_user_id = 0 and u.dept_id > 0, 1, 0), u.position_name, r.role_code, 1
FROM `sys_user` u
LEFT JOIN `sys_user_role` ur ON ur.user_id = u.id AND ur.is_deleted = 0
LEFT JOIN `sys_role` r ON r.id = ur.role_id AND r.is_deleted = 0
WHERE u.is_deleted = 0
  AND u.dept_id > 0
ON DUPLICATE KEY UPDATE
  `is_primary` = VALUES(`is_primary`),
  `position_name` = VALUES(`position_name`),
  `enabled` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_dept` (`dept_code`, `dept_name`, `parent_id`, `dept_type`, `sort_no`, `dept_status`, `source_type`, `sync_status`)
VALUES
('DIV_NIGHT_02_UAT', '夜经济事业二部', 0, 2, 200, 1, 'SEED', 'SYNCED')
ON DUPLICATE KEY UPDATE `dept_status`=1, `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_dept` (`dept_code`, `dept_name`, `parent_id`, `dept_type`, `sort_no`, `dept_status`, `source_type`, `sync_status`)
SELECT 'OFFICE_FUJIAN_UAT', '福建办事处', d.id, 3, 210, 1, 'SEED', 'SYNCED'
FROM `sys_dept` d
WHERE d.dept_code = 'DIV_NIGHT_02_UAT'
ON DUPLICATE KEY UPDATE `parent_id`=VALUES(`parent_id`), `dept_status`=1, `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_dept` (`dept_code`, `dept_name`, `parent_id`, `dept_type`, `sort_no`, `dept_status`, `source_type`, `sync_status`)
SELECT child.dept_code, child.dept_name, p.id, 4, child.sort_no, 1, 'SEED', 'SYNCED'
FROM `sys_dept` p
JOIN (
  SELECT 'TEAM_MINBEI_UAT' dept_code, '闽北组' dept_name, 211 sort_no
  UNION ALL SELECT 'TEAM_MINNAN_UAT', '闽南组', 212
) child
WHERE p.dept_code = 'OFFICE_FUJIAN_UAT'
ON DUPLICATE KEY UPDATE `parent_id`=VALUES(`parent_id`), `dept_status`=1, `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_user` (`employee_no`, `username`, `mobile`, `gender`, `position_name`, `job_title`, `dept_id`, `division_id`, `office_id`, `manager_user_id`, `user_status`)
SELECT 'UAT_WJZ', '吴江中', '13920000001', 1, '闽北组代管负责人', '办事处负责人（代管）', team.id, divi.id, office.id, 0, 1
FROM `sys_dept` team
JOIN `sys_dept` office ON office.dept_code = 'OFFICE_FUJIAN_UAT'
JOIN `sys_dept` divi ON divi.dept_code = 'DIV_NIGHT_02_UAT'
WHERE team.dept_code = 'TEAM_MINBEI_UAT'
ON DUPLICATE KEY UPDATE
  `username`=VALUES(`username`), `position_name`=VALUES(`position_name`), `job_title`=VALUES(`job_title`),
  `dept_id`=VALUES(`dept_id`), `division_id`=VALUES(`division_id`), `office_id`=VALUES(`office_id`),
  `user_status`=1, `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_user` (`employee_no`, `username`, `mobile`, `gender`, `position_name`, `job_title`, `dept_id`, `division_id`, `office_id`, `manager_user_id`, `user_status`)
SELECT 'UAT_WLY', '吴莲玉', '13920000002', 2, '闽南组代管负责人', '办事处负责人（代管）', team.id, divi.id, office.id, 0, 1
FROM `sys_dept` team
JOIN `sys_dept` office ON office.dept_code = 'OFFICE_FUJIAN_UAT'
JOIN `sys_dept` divi ON divi.dept_code = 'DIV_NIGHT_02_UAT'
WHERE team.dept_code = 'TEAM_MINNAN_UAT'
ON DUPLICATE KEY UPDATE
  `username`=VALUES(`username`), `position_name`=VALUES(`position_name`), `job_title`=VALUES(`job_title`),
  `dept_id`=VALUES(`dept_id`), `division_id`=VALUES(`division_id`), `office_id`=VALUES(`office_id`),
  `user_status`=1, `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_user` (`employee_no`, `username`, `mobile`, `gender`, `position_name`, `job_title`, `dept_id`, `division_id`, `office_id`, `manager_user_id`, `user_status`)
SELECT 'UAT_LXY', '刘翔宇', '13920000003', 1, '夜经济事业二部总监', '事业部总监', divi.id, divi.id, 0, 0, 1
FROM `sys_dept` divi
WHERE divi.dept_code = 'DIV_NIGHT_02_UAT'
ON DUPLICATE KEY UPDATE
  `username`=VALUES(`username`), `position_name`=VALUES(`position_name`), `job_title`=VALUES(`job_title`),
  `dept_id`=VALUES(`dept_id`), `division_id`=VALUES(`division_id`),
  `user_status`=1, `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_user_role` (`user_id`, `role_id`)
SELECT u.id, r.id
FROM `sys_user` u
JOIN `sys_role` r
WHERE (u.employee_no IN ('UAT_WJZ','UAT_WLY') AND r.role_code IN ('ROLE_OFFICE_MANAGER'))
   OR (u.employee_no = 'UAT_LXY' AND r.role_code = 'ROLE_DIVISION_DIRECTOR')
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_user_data_scope` (`user_id`, `owner_user_id`, `scope_type`, `legacy_scope_type`, `dept_id`, `include_children`, `target_user_id`, `legacy_user_id`, `enabled`, `remark`)
SELECT u.id, u.id, 'CUSTOM_DEPT', 1, d.id, 1, 0, 0, 1, 'UAT 代管授权'
FROM `sys_user` u
JOIN `sys_dept` d
WHERE (u.employee_no = 'UAT_WJZ' AND d.dept_code = 'TEAM_MINBEI_UAT')
   OR (u.employee_no = 'UAT_WLY' AND d.dept_code IN ('TEAM_MINNAN_UAT','OFFICE_FUJIAN_UAT'))
ON DUPLICATE KEY UPDATE
  `include_children`=VALUES(`include_children`),
  `enabled`=1,
  `is_deleted`=0,
  `remark`=VALUES(`remark`),
  `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('SYSTEM_DATA_SCOPE_ROLE_GET', '查询角色数据权限', 'GET', '/api/v1/system/data-scope/role/{roleId}', 'api:system:data-scope-role-get', 1),
('SYSTEM_DATA_SCOPE_ROLE_CREATE', '新增角色数据权限', 'POST', '/api/v1/system/data-scope/role', 'api:system:data-scope-role-create', 1),
('SYSTEM_DATA_SCOPE_ROLE_UPDATE', '修改角色数据权限', 'PUT', '/api/v1/system/data-scope/role/{id}', 'api:system:data-scope-role-update', 1),
('SYSTEM_DATA_SCOPE_ROLE_DELETE', '删除角色数据权限', 'DELETE', '/api/v1/system/data-scope/role/{id}', 'api:system:data-scope-role-delete', 1),
('SYSTEM_DATA_SCOPE_USER_GET', '查询用户数据权限', 'GET', '/api/v1/system/data-scope/user/{userId}', 'api:system:data-scope-user-get', 1),
('SYSTEM_DATA_SCOPE_USER_CREATE', '新增用户数据权限', 'POST', '/api/v1/system/data-scope/user', 'api:system:data-scope-user-create', 1),
('SYSTEM_DATA_SCOPE_USER_UPDATE', '修改用户数据权限', 'PUT', '/api/v1/system/data-scope/user/{id}', 'api:system:data-scope-user-update', 1),
('SYSTEM_DATA_SCOPE_USER_DELETE', '删除用户数据权限', 'DELETE', '/api/v1/system/data-scope/user/{id}', 'api:system:data-scope-user-delete', 1),
('SYSTEM_DATA_SCOPE_CURRENT', '查询当前有效数据权限', 'GET', '/api/v1/system/data-scope/current', 'api:system:data-scope-current', 1),
('SYSTEM_DATA_SCOPE_VISIBLE_DEPTS', '查询可见部门', 'GET', '/api/v1/system/data-scope/visible-depts', 'api:system:data-scope-visible-depts', 1),
('SYSTEM_DATA_SCOPE_VISIBLE_USERS', '查询可见人员', 'GET', '/api/v1/system/data-scope/visible-users', 'api:system:data-scope-visible-users', 1),
('SYSTEM_ORG_TREE', '系统组织树', 'GET', '/api/v1/system/org/tree', 'api:system:org-tree', 1),
('SYSTEM_ORG_USERS', '系统组织人员', 'GET', '/api/v1/system/org/users', 'api:system:org-users', 1),
('SYSTEM_ORG_SYNC_FEISHU', '异步同步飞书组织', 'POST', '/api/v1/system/org/sync-feishu', 'api:system:org-sync-feishu', 1),
('SYSTEM_ORG_SYNC_TASK', '查询组织同步任务', 'GET', '/api/v1/system/org/sync-task/{taskNo}', 'api:system:org-sync-task', 1)
ON DUPLICATE KEY UPDATE
  `api_name`=VALUES(`api_name`),
  `http_method`=VALUES(`http_method`),
  `api_path`=VALUES(`api_path`),
  `permission_code`=VALUES(`permission_code`),
  `api_status`=VALUES(`api_status`),
  `is_deleted`=0,
  `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_ADMIN','ROLE_SALES_MANAGEMENT','ROLE_MARKETING_MANAGER')
  AND a.api_code IN (
    'SYSTEM_DATA_SCOPE_ROLE_GET','SYSTEM_DATA_SCOPE_ROLE_CREATE','SYSTEM_DATA_SCOPE_ROLE_UPDATE','SYSTEM_DATA_SCOPE_ROLE_DELETE',
    'SYSTEM_DATA_SCOPE_USER_GET','SYSTEM_DATA_SCOPE_USER_CREATE','SYSTEM_DATA_SCOPE_USER_UPDATE','SYSTEM_DATA_SCOPE_USER_DELETE',
    'SYSTEM_DATA_SCOPE_CURRENT','SYSTEM_DATA_SCOPE_VISIBLE_DEPTS','SYSTEM_DATA_SCOPE_VISIBLE_USERS',
    'SYSTEM_ORG_TREE','SYSTEM_ORG_USERS','SYSTEM_ORG_SYNC_FEISHU','SYSTEM_ORG_SYNC_TASK'
  )
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;
