-- V25: Full 37 button permissions aligned with mapping table.
-- WHY: V24 used inconsistent naming (e.g. btn:system-menu:save vs btn:system:menu-save).
--      This migration fixes all permission_code to match the mapping table, adds missing buttons,
--      registers missing API permissions, and introduces btn_button_api_mapping table for
--      automatic button-API permission association during role authorization.

-- ============================================================
-- Part 1: Fix existing button permission_codes to match mapping table
-- ============================================================

-- Work plan: update, delete are extras from V24, keep them but fix naming if needed
-- (create & approve already correct)

-- Work result: update, delete are extras, keep them
-- (create & audit already correct)

-- Daily report: add delete button
INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'DAILY_REPORT_DELETE', '删除日报', 3, 'btn:daily-report:delete', 2, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_REPORT_DAILY' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- Fix score:submit -> evaluation:score-submit
UPDATE `sys_menu`
SET `permission_code` = 'btn:evaluation:score-submit', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SCORE_SUBMIT' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:evaluation:score-submit' OR `permission_code` IS NULL);

-- Fix ranking:refresh -> evaluation:ranking-refresh
UPDATE `sys_menu`
SET `permission_code` = 'btn:evaluation:ranking-refresh', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'RANKING_REFRESH' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:evaluation:ranking-refresh' OR `permission_code` IS NULL);

-- Fix indicator:create -> target:indicator-create
UPDATE `sys_menu`
SET `permission_code` = 'btn:target:indicator-create', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'INDICATOR_CREATE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:target:indicator-create' OR `permission_code` IS NULL);

-- Fix target-monthly:import -> target:monthly-import
UPDATE `sys_menu`
SET `permission_code` = 'btn:target:monthly-import', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'TARGET_MONTHLY_IMPORT' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:target:monthly-import' OR `permission_code` IS NULL);

-- Fix feishu:sync -> org:feishu-sync
UPDATE `sys_menu`
SET `permission_code` = 'btn:org:feishu-sync', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'FEISHU_SYNC' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:org:feishu-sync' OR `permission_code` IS NULL);

-- Fix system-menu:save -> system:menu-save
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:menu-save', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_MENU_SAVE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:menu-save' OR `permission_code` IS NULL);

-- Fix system-menu:delete -> system:menu-delete
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:menu-delete', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_MENU_DELETE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:menu-delete' OR `permission_code` IS NULL);

-- Fix system-api:save -> system:api-permission-save
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:api-permission-save', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_API_SAVE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:api-permission-save' OR `permission_code` IS NULL);

-- Fix system-api:delete -> system:api-permission-delete
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:api-permission-delete', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_API_DELETE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:api-permission-delete' OR `permission_code` IS NULL);

-- Fix system-config:save -> system:config-save
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:config-save', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_CONFIG_SAVE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:config-save' OR `permission_code` IS NULL);

-- Fix system-config:delete -> system:config-delete
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:config-delete', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_CONFIG_DELETE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:config-delete' OR `permission_code` IS NULL);

-- Fix system-dict:save -> system:dict-item-save
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:dict-item-save', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_DICT_SAVE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:dict-item-save' OR `permission_code` IS NULL);

-- Fix system-dict:delete -> system:dict-item-delete
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:dict-item-delete', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_DICT_DELETE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:dict-item-delete' OR `permission_code` IS NULL);

-- Fix system-button:save -> system:button-save
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:button-save', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_BUTTON_SAVE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:button-save' OR `permission_code` IS NULL);

-- Fix system-button:delete -> system:button-delete
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:button-delete', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_BUTTON_DELETE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:button-delete' OR `permission_code` IS NULL);

-- Fix system-role:save -> system:role-save
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:role-save', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_ROLE_SAVE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:role-save' OR `permission_code` IS NULL);

-- Fix system-role:delete -> system:role-delete
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:role-delete', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_ROLE_DELETE' AND `is_deleted = 0
  AND (`permission_code` != 'btn:system:role-delete' OR `permission_code` IS NULL);

-- Replace single system-role:auth with 3 separate buttons: assign-menus, assign-apis, assign-buttons
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:role-assign-menus', `menu_name` = '分配菜单权限', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_ROLE_AUTH' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:role-assign-menus' OR `permission_code` IS NULL);

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_ROLE_ASSIGN_APIS', '分配API权限', 3, 'btn:system:role-assign-apis', 4, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SYSTEM_ROLES' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_ROLE_ASSIGN_BUTTONS', '分配按钮权限', 3, 'btn:system:role-assign-buttons', 5, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SYSTEM_ROLES' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- Fix system-user:assign-role -> system:assign-user-roles
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:assign-user-roles', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_USER_ASSIGN_ROLE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:assign-user-roles' OR `permission_code` IS NULL);

-- Fix system-user:assign-scope -> system:assign-user-data-scope
UPDATE `sys_menu`
SET `permission_code` = 'btn:system:assign-user-data-scope', `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` = 'SYSTEM_USER_ASSIGN_SCOPE' AND `is_deleted` = 0
  AND (`permission_code` != 'btn:system:assign-user-data-scope' OR `permission_code` IS NULL);

-- ============================================================
-- Part 2: Add missing buttons (data-scope CRUD + button-batch-init + org-sync-feishu)
-- ============================================================

-- Role data-scope buttons (parent: PC_SYSTEM_ROLES)
INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_DATA_SCOPE_ROLE_CREATE', '创建角色数据权限', 3, 'btn:system:data-scope-role-create', 6, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SYSTEM_ROLES' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_DATA_SCOPE_ROLE_UPDATE', '更新角色数据权限', 3, 'btn:system:data-scope-role-update', 7, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SYSTEM_ROLES' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_DATA_SCOPE_ROLE_DELETE', '删除角色数据权限', 3, 'btn:system:data-scope-role-delete', 8, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SYSTEM_ROLES' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- User data-scope buttons (parent: PC_SYSTEM_USERS)
INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_DATA_SCOPE_USER_CREATE', '创建用户数据权限', 3, 'btn:system:data-scope-user-create', 3, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SYSTEM_USERS' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_DATA_SCOPE_USER_UPDATE', '更新用户数据权限', 3, 'btn:system:data-scope-user-update', 4, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SYSTEM_USERS' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_DATA_SCOPE_USER_DELETE', '删除用户数据权限', 3, 'btn:system:data-scope-user-delete', 5, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SYSTEM_USERS' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- Button batch-init (parent: PC_SYSTEM)
INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_BUTTON_BATCH_INIT', '批量初始化按钮', 3, 'btn:system:button-batch-init', 11, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SYSTEM' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- Org sync feishu (parent: PC_SYSTEM)
INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_ORG_SYNC_FEISHU', '飞书组织同步', 3, 'btn:system:org-sync-feishu', 12, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SYSTEM' AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `menu_type` = 3,
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = 0,
  `menu_status` = 1,
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- ============================================================
-- Part 3: Create btn_button_api_mapping table
-- ============================================================
-- Maps each button permission_code to one or more API permission_codes.
-- When role is assigned buttons, the system auto-associates the corresponding API permissions.

CREATE TABLE IF NOT EXISTS `btn_button_api_mapping` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `button_code` VARCHAR(128) NOT NULL COMMENT '按钮权限标识 (btn:xxx)',
  `api_code`    VARCHAR(128) NOT NULL COMMENT 'API权限标识 (api:xxx)',
  `sort_no`     INT          NOT NULL DEFAULT 0 COMMENT '排序号',
  `create_by`   VARCHAR(64)  DEFAULT NULL COMMENT '创建人',
  `update_by`   VARCHAR(64)  DEFAULT NULL COMMENT '更新人',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `version`     INT          NOT NULL DEFAULT 0 COMMENT '乐观锁',
  `is_deleted`  TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0=有效, 1=删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_button_api` (`button_code`, `api_code`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='按钮与API权限映射表';

-- Seed all 37 button-to-API mappings from the mapping table.
-- When a role is assigned a button, the backend auto-joins this table to grant the corresponding API permissions.

INSERT INTO `btn_button_api_mapping` (`button_code`, `api_code`, `sort_no`) VALUES
-- 1. btn:work-plan:create
('btn:work-plan:create', 'api:process:work-plan-save', 1),
-- 2. btn:work-plan:approve
('btn:work-plan:approve', 'api:process:work-plan-approve', 1),
-- 3. btn:work-result:create
('btn:work-result:create', 'api:process:work-result-save', 1),
-- 4. btn:work-result:audit
('btn:work-result:audit', 'api:process:work-result-audit', 1),
-- 5. btn:daily-report:save
('btn:daily-report:save', 'api:process:daily-report-save', 1),
-- 6. btn:daily-report:delete
('btn:daily-report:delete', 'api:process:daily-report-delete', 1),
-- 7. btn:evaluation:create
('btn:evaluation:create', 'api:evaluation:create', 1),
-- 8. btn:evaluation:score-submit
('btn:evaluation:score-submit', 'api:evaluation:score-submit', 1),
-- 9. btn:evaluation:ranking-refresh
('btn:evaluation:ranking-refresh', 'api:ranking:snapshot-refresh', 1),
-- 10. btn:target:indicator-create
('btn:target:indicator-create', 'api:target:indicator-create', 1),
-- 11. btn:target:monthly-import
('btn:target:monthly-import', 'api:target:monthly-import', 1),
-- 12. btn:org:feishu-sync
('btn:org:feishu-sync', 'api:org:feishu-sync-from-openapi', 1),
-- 13. btn:system:menu-save
('btn:system:menu-save', 'api:system:menu-save', 1),
-- 14. btn:system:menu-delete
('btn:system:menu-delete', 'api:system:menu-delete', 1),
-- 15. btn:system:api-permission-save
('btn:system:api-permission-save', 'api:system:api-permission-save', 1),
-- 16. btn:system:api-permission-delete
('btn:system:api-permission-delete', 'api:system:api-permission-delete', 1),
-- 17. btn:system:config-save
('btn:system:config-save', 'api:system:config-save', 1),
-- 18. btn:system:config-delete
('btn:system:config-delete', 'api:system:config-delete', 1),
-- 19. btn:system:dict-item-save
('btn:system:dict-item-save', 'api:system:dict-item-save', 1),
-- 20. btn:system:dict-item-delete
('btn:system:dict-item-delete', 'api:system:dict-item-delete', 1),
-- 21. btn:system:role-save
('btn:system:role-save', 'api:system:role-save', 1),
-- 22. btn:system:role-delete
('btn:system:role-delete', 'api:system:role-delete', 1),
-- 23. btn:system:role-assign-menus
('btn:system:role-assign-menus', 'api:system:role-assign-menus', 1),
-- 24. btn:system:role-assign-apis
('btn:system:role-assign-apis', 'api:system:role-assign-apis', 1),
-- 25. btn:system:role-assign-buttons
('btn:system:role-assign-buttons', 'api:system:role-assign-buttons', 1),
-- 26. btn:system:assign-user-roles
('btn:system:assign-user-roles', 'api:system:assign-user-roles', 1),
-- 27. btn:system:assign-user-data-scope
('btn:system:assign-user-data-scope', 'api:system:assign-user-data-scope', 1),
-- 28. btn:system:data-scope-role-create
('btn:system:data-scope-role-create', 'api:system:data-scope-role-create', 1),
-- 29. btn:system:data-scope-role-update
('btn:system:data-scope-role-update', 'api:system:data-scope-role-update', 1),
-- 30. btn:system:data-scope-role-delete
('btn:system:data-scope-role-delete', 'api:system:data-scope-role-delete', 1),
-- 31. btn:system:data-scope-user-create
('btn:system:data-scope-user-create', 'api:system:data-scope-user-create', 1),
-- 32. btn:system:data-scope-user-update
('btn:system:data-scope-user-update', 'api:system:data-scope-user-update', 1),
-- 33. btn:system:data-scope-user-delete
('btn:system:data-scope-user-delete', 'api:system:data-scope-user-delete', 1),
-- 34. btn:system:button-save
('btn:system:button-save', 'api:system:button-save', 1),
-- 35. btn:system:button-delete
('btn:system:button-delete', 'api:system:button-delete', 1),
-- 36. btn:system:button-batch-init
('btn:system:button-batch-init', 'api:system:button-batch-init', 1),
-- 37. btn:system:org-sync-feishu
('btn:system:org-sync-feishu', 'api:system:org-sync-feishu', 1)
ON DUPLICATE KEY UPDATE
  `sort_no` = VALUES(`sort_no`),
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- ============================================================
-- Part 4: Register missing API permissions for daily-report:delete and button-batch-init
-- ============================================================

INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('PROCESS_DAILY_REPORT_DELETE', '删除日报', 'DELETE', '/api/v1/daily-report/delete/*', 'api:process:daily-report-delete', 1),
('SYSTEM_BUTTON_BATCH_INIT', '批量初始化按钮', 'POST', '/api/v1/button/batch-init', 'api:system:button-batch-init', 1)
ON DUPLICATE KEY UPDATE
  `api_name` = VALUES(`api_name`),
  `http_method` = VALUES(`http_method`),
  `api_path` = VALUES(`api_path`),
  `permission_code` = VALUES(`permission_code`),
  `api_status` = VALUES(`api_status`),
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- ============================================================
-- Part 5: Grant all new buttons and API permissions to ROLE_ADMIN
-- ============================================================

-- Grant all button-type menus to ROLE_ADMIN (idempotent, includes newly added buttons)
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM `sys_role` r
JOIN `sys_menu` m
WHERE r.role_code = 'ROLE_ADMIN'
  AND m.menu_type = 3
  AND m.permission_code LIKE 'btn:%'
  AND m.is_deleted = 0
  AND r.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- Grant new API permissions to ROLE_ADMIN
INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code = 'ROLE_ADMIN'
  AND a.permission_code IN (
    'api:process:daily-report-delete',
    'api:system:button-batch-init'
  )
  AND r.is_deleted = 0
  AND a.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- ============================================================
-- Part 6: Add index for button_api_mapping lookups
-- ============================================================
CREATE INDEX IF NOT EXISTS `idx_button_code` ON `btn_button_api_mapping` (`button_code`, `is_deleted`);
CREATE INDEX IF NOT EXISTS `idx_api_code` ON `btn_button_api_mapping` (`api_code`, `is_deleted`);
