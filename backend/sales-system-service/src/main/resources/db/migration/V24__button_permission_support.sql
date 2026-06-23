-- Button permission support: add button management API permissions and seed common buttons.
-- WHY: Buttons are stored as sys_menu with menu_type=3; frontend will control visibility by permission_code.

-- 1. Register API permissions for button management endpoints.
INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('SYSTEM_BUTTON_LIST', '查询按钮列表', 'GET', '/api/v1/button/list', 'api:system:button-list', 1),
('SYSTEM_BUTTON_SAVE', '保存按钮', 'POST', '/api/v1/button/save', 'api:system:button-save', 1),
('SYSTEM_BUTTON_DELETE', '删除按钮', 'DELETE', '/api/v1/button/delete/*', 'api:system:button-delete', 1),
('SYSTEM_ROLE_BUTTONS', '查询角色已授权按钮', 'GET', '/api/v1/role/*/buttons', 'api:system:role-buttons', 1),
('SYSTEM_ROLE_ASSIGN_BUTTONS', '配置角色按钮授权', 'POST', '/api/v1/role/assign-buttons', 'api:system:role-assign-buttons', 1)
ON DUPLICATE KEY UPDATE
  `api_name` = VALUES(`api_name`),
  `http_method` = VALUES(`http_method`),
  `api_path` = VALUES(`api_path`),
  `permission_code` = VALUES(`permission_code`),
  `api_status` = VALUES(`api_status`),
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- 2. Grant button management APIs to ROLE_ADMIN.
INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code = 'ROLE_ADMIN'
  AND a.permission_code IN (
    'api:system:button-list',
    'api:system:button-save',
    'api:system:button-delete',
    'api:system:role-buttons',
    'api:system:role-assign-buttons'
  )
  AND r.is_deleted = 0
  AND a.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

-- 3. Seed common buttons aligned with frontend defaultButtonConfigs.
--    Each INSERT selects the correct parent menu by menu_code and skips if the parent does not exist.
INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'WORK_PLAN_CREATE', '新增计划', 3, 'btn:work-plan:create', 1, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_PROCESS_PLANS' AND m.is_deleted = 0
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
SELECT m.id, 'WORK_PLAN_UPDATE', '编辑计划', 3, 'btn:work-plan:update', 2, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_PROCESS_PLANS' AND m.is_deleted = 0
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
SELECT m.id, 'WORK_PLAN_DELETE', '删除计划', 3, 'btn:work-plan:delete', 3, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_PROCESS_PLANS' AND m.is_deleted = 0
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
SELECT m.id, 'WORK_PLAN_APPROVE', '审核计划', 3, 'btn:work-plan:approve', 4, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_PROCESS_PLANS' AND m.is_deleted = 0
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
SELECT m.id, 'WORK_RESULT_CREATE', '新增结果', 3, 'btn:work-result:create', 1, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_PROCESS_RESULTS' AND m.is_deleted = 0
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
SELECT m.id, 'WORK_RESULT_UPDATE', '编辑结果', 3, 'btn:work-result:update', 2, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_PROCESS_RESULTS' AND m.is_deleted = 0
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
SELECT m.id, 'WORK_RESULT_DELETE', '删除结果', 3, 'btn:work-result:delete', 3, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_PROCESS_RESULTS' AND m.is_deleted = 0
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
SELECT m.id, 'WORK_RESULT_AUDIT', '审核结果', 3, 'btn:work-result:audit', 4, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_PROCESS_RESULTS' AND m.is_deleted = 0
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
SELECT m.id, 'DAILY_REPORT_SAVE', '保存日报', 3, 'btn:daily-report:save', 1, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'EVALUATION_CREATE', '创建评价', 3, 'btn:evaluation:create', 1, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_EVALUATION_LIST' AND m.is_deleted = 0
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
SELECT m.id, 'SCORE_SUBMIT', '提交评分', 3, 'btn:score:submit', 1, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_SCORE_LIST' AND m.is_deleted = 0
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
SELECT m.id, 'RANKING_REFRESH', '刷新排行', 3, 'btn:ranking:refresh', 1, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_RANKING' AND m.is_deleted = 0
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
SELECT m.id, 'INDICATOR_CREATE', '新增指标', 3, 'btn:indicator:create', 1, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_TARGET_INDICATORS' AND m.is_deleted = 0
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
SELECT m.id, 'TARGET_MONTHLY_IMPORT', '导入目标', 3, 'btn:target-monthly:import', 1, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_TARGET_MONTHLY' AND m.is_deleted = 0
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
SELECT m.id, 'FEISHU_SYNC', '飞书同步', 3, 'btn:feishu:sync', 1, 0, 1
FROM `sys_menu` m WHERE m.menu_code = 'PC_FEISHU_CONTACT_SYNC' AND m.is_deleted = 0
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

-- System management buttons (parent is the PC_SYSTEM module menu).
INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_MENU_SAVE', '新增菜单', 3, 'btn:system-menu:save', 1, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_MENU_DELETE', '删除菜单', 3, 'btn:system-menu:delete', 2, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_API_SAVE', '新增API权限', 3, 'btn:system-api:save', 3, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_API_DELETE', '删除API权限', 3, 'btn:system-api:delete', 4, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_CONFIG_SAVE', '新增参数', 3, 'btn:system-config:save', 5, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_CONFIG_DELETE', '删除参数', 3, 'btn:system-config:delete', 6, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_DICT_SAVE', '新增字典', 3, 'btn:system-dict:save', 7, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_DICT_DELETE', '删除字典', 3, 'btn:system-dict:delete', 8, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_BUTTON_SAVE', '新增按钮', 3, 'btn:system-button:save', 9, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_BUTTON_DELETE', '删除按钮', 3, 'btn:system-button:delete', 10, 0, 1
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

INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `permission_code`, `sort_no`, `visible`, `menu_status`)
SELECT m.id, 'SYSTEM_ROLE_SAVE', '新增角色', 3, 'btn:system-role:save', 1, 0, 1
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
SELECT m.id, 'SYSTEM_ROLE_DELETE', '删除角色', 3, 'btn:system-role:delete', 2, 0, 1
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
SELECT m.id, 'SYSTEM_ROLE_AUTH', '角色授权', 3, 'btn:system-role:auth', 3, 0, 1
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
SELECT m.id, 'SYSTEM_USER_ASSIGN_ROLE', '分配角色', 3, 'btn:system-user:assign-role', 1, 0, 1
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
SELECT m.id, 'SYSTEM_USER_ASSIGN_SCOPE', '数据权限', 3, 'btn:system-user:assign-scope', 2, 0, 1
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

-- 4. Grant all seeded buttons to ROLE_ADMIN so the admin can see them by default.
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM `sys_role` r
JOIN `sys_menu` m
WHERE r.role_code = 'ROLE_ADMIN'
  AND m.menu_type = 3
  AND m.permission_code LIKE 'btn:%'
  AND r.is_deleted = 0
  AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;
