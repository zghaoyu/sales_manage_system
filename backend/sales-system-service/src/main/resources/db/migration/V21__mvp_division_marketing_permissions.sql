-- MVP division director and marketing management endpoint/menu permissions.
-- WHY: New dashboard-service endpoints are protected by gateway permission-code rules.

INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('PROCESS_WORK_PLAN_CHANGE_APPLY', '提交工作计划变更申请', 'POST', '/api/v1/work-plan/change/apply', 'api:process:work-plan-change-apply', 1),
('PROCESS_WORK_PLAN_CHANGE_APPROVE', '审批工作计划变更申请', 'POST', '/api/v1/work-plan/change/approve', 'api:process:work-plan-change-approve', 1),
('PROCESS_WORK_PLAN_CHANGE_MY_LIST', '查询我的工作计划变更', 'GET', '/api/v1/work-plan/change/my-list', 'api:process:work-plan-change-my-list', 1),
('PROCESS_WORK_PLAN_CHANGE_PENDING_APPROVE', '查询待审批工作计划变更', 'GET', '/api/v1/work-plan/change/pending-approve', 'api:process:work-plan-change-pending-approve', 1),
('PROCESS_WEEKLY_REPORT_SAVE', '保存周报', 'POST', '/api/v1/weekly-report/save', 'api:process:weekly-report-save', 1),
('MOBILE_DIVISION_CURRENT_PROFILE', '事业部总监当前身份', 'GET', '/api/v1/mobile/division/current-profile', 'api:mobile-division:current-profile', 1),
('MOBILE_DIVISION_DATA_SCOPE', '事业部总监数据范围', 'GET', '/api/v1/mobile/division/data-scope', 'api:mobile-division:data-scope', 1),
('MOBILE_DIVISION_ENTRY_CONFIG', '事业部总监入口配置', 'GET', '/api/v1/mobile/division/entry-config', 'api:mobile-division:entry-config', 1),
('MARKETING_DASHBOARD', '营销管理监督看板', 'GET', '/api/v1/marketing/dashboard', 'api:marketing:dashboard', 1)
ON DUPLICATE KEY UPDATE
  `api_name` = VALUES(`api_name`),
  `http_method` = VALUES(`http_method`),
  `api_path` = VALUES(`api_path`),
  `permission_code` = VALUES(`permission_code`),
  `api_status` = VALUES(`api_status`),
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_menu` (
  `parent_id`,
  `menu_code`,
  `menu_name`,
  `menu_type`,
  `path`,
  `component`,
  `icon`,
  `permission_code`,
  `sort_no`,
  `visible`,
  `menu_status`
)
VALUES
(0, 'PC_MARKETING', '营销管理', 1, '/marketing', 'AdminLayout', 'DataAnalysis', 'menu:pc:marketing', 55, 1, 1)
ON DUPLICATE KEY UPDATE
  `menu_name` = VALUES(`menu_name`),
  `path` = VALUES(`path`),
  `component` = VALUES(`component`),
  `icon` = VALUES(`icon`),
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = VALUES(`visible`),
  `menu_status` = VALUES(`menu_status`),
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_menu` (
  `parent_id`,
  `menu_code`,
  `menu_name`,
  `menu_type`,
  `path`,
  `component`,
  `icon`,
  `permission_code`,
  `sort_no`,
  `visible`,
  `menu_status`
)
SELECT parent.id, child.menu_code, child.menu_name, 2, child.path, child.component, child.icon, child.permission_code, child.sort_no, 1, 1
FROM `sys_menu` parent
JOIN (
  SELECT 'PC_MARKETING' parent_code, 'PC_MARKETING_DASHBOARD' menu_code, '监督看板' menu_name, '/marketing/dashboard' path, 'sales-management/SalesManagementOpsView' component, 'DataAnalysis' icon, 'menu:pc:marketing:dashboard' permission_code, 10 sort_no
  UNION ALL SELECT 'PC_MARKETING', 'PC_MARKETING_KEY_PROJECT', '重点项目监督', '/marketing/key-project-supervision', 'sales-management/SalesManagementOpsView', 'Flag', 'menu:pc:marketing:key-project', 20
  UNION ALL SELECT 'PC_MARKETING', 'PC_MARKETING_ACTUAL_REVIEW', '实际完成审查', '/marketing/actual-review', 'sales-management/SalesManagementOpsView', 'DocumentChecked', 'menu:pc:marketing:actual-review', 30
  UNION ALL SELECT 'PC_MARKETING', 'PC_MARKETING_REPORT_CENTER', '报告中心', '/marketing/report-center', 'sales-management/SalesManagementOpsView', 'Document', 'menu:pc:marketing:report-center', 40
) child ON child.parent_code = parent.menu_code
WHERE parent.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `path` = VALUES(`path`),
  `component` = VALUES(`component`),
  `icon` = VALUES(`icon`),
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = VALUES(`visible`),
  `menu_status` = VALUES(`menu_status`),
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code = 'ROLE_SALES_DIRECTOR'
  AND a.api_code IN (
    'PROCESS_WORK_PLAN_CHANGE_APPLY',
    'PROCESS_WORK_PLAN_CHANGE_MY_LIST',
    'PROCESS_WEEKLY_REPORT_SAVE'
  )
ON DUPLICATE KEY UPDATE `is_deleted` = 0, `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code = 'ROLE_OFFICE_MANAGER'
  AND a.api_code IN (
    'PROCESS_WORK_PLAN_CHANGE_APPROVE',
    'PROCESS_WORK_PLAN_CHANGE_PENDING_APPROVE'
  )
ON DUPLICATE KEY UPDATE `is_deleted` = 0, `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code = 'ROLE_DIVISION_DIRECTOR'
  AND a.api_code IN (
    'MOBILE_DIVISION_CURRENT_PROFILE',
    'MOBILE_DIVISION_DATA_SCOPE',
    'MOBILE_DIVISION_ENTRY_CONFIG'
  )
ON DUPLICATE KEY UPDATE `is_deleted` = 0, `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_MARKETING_MANAGER', 'ROLE_SALES_MANAGEMENT')
  AND a.api_code IN (
    'PROCESS_WORK_PLAN_CHANGE_APPLY',
    'PROCESS_WORK_PLAN_CHANGE_APPROVE',
    'PROCESS_WORK_PLAN_CHANGE_MY_LIST',
    'PROCESS_WORK_PLAN_CHANGE_PENDING_APPROVE',
    'PROCESS_WEEKLY_REPORT_SAVE',
    'MOBILE_DIVISION_CURRENT_PROFILE',
    'MOBILE_DIVISION_DATA_SCOPE',
    'MOBILE_DIVISION_ENTRY_CONFIG',
    'MARKETING_DASHBOARD'
  )
ON DUPLICATE KEY UPDATE `is_deleted` = 0, `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM `sys_role` r
JOIN `sys_menu` m ON m.is_deleted = 0
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_MARKETING_MANAGER', 'ROLE_SALES_MANAGEMENT')
  AND m.menu_code IN (
    'PC_MARKETING',
    'PC_MARKETING_DASHBOARD',
    'PC_MARKETING_KEY_PROJECT',
    'PC_MARKETING_ACTUAL_REVIEW',
    'PC_MARKETING_REPORT_CENTER'
  )
ON DUPLICATE KEY UPDATE `is_deleted` = 0, `update_time` = CURRENT_TIMESTAMP;
