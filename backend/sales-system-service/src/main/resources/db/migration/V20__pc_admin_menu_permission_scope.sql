-- 收敛 PC 管理后台菜单授权。
-- WHY: 早期 MVP 为联调给所有样例角色授权了一级 PC 菜单，导致销售主任等移动端角色登录 PC 后看到全部后台菜单。
-- This migration keeps old menu rows for audit/config visibility, and uses PC_* menu codes for effective PC routing.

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
(0, 'PC_WORKBENCH', '首页', 1, '/dashboard', 'AdminLayout', 'HomeFilled', 'menu:pc:workbench', 10, 1, 1),
(0, 'PC_TARGET', '目标管理', 1, '/target', 'AdminLayout', 'Aim', 'menu:pc:target', 20, 1, 1),
(0, 'PC_PROCESS', '工作过程', 1, '/process', 'AdminLayout', 'List', 'menu:pc:process', 30, 1, 1),
(0, 'PC_EVALUATION', '评价评分', 1, '/evaluation', 'AdminLayout', 'Star', 'menu:pc:evaluation', 40, 1, 1),
(0, 'PC_DASHBOARD', '分析看板', 1, '/analytics', 'AdminLayout', 'DataAnalysis', 'menu:pc:dashboard', 50, 1, 1),
(0, 'PC_WORKFLOW', '审批中心', 1, '/workflow', 'AdminLayout', 'Operation', 'menu:pc:workflow', 60, 1, 1),
(0, 'PC_FEISHU', '飞书集成', 1, '/feishu', 'AdminLayout', 'Connection', 'menu:pc:feishu', 70, 1, 1),
(0, 'PC_SYSTEM', '系统管理', 1, '/system', 'AdminLayout', 'Setting', 'menu:pc:system', 80, 1, 1)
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
  SELECT 'PC_TARGET' parent_code, 'PC_TARGET_INDICATORS' menu_code, '指标库' menu_name, '/target/indicators' path, 'target/IndicatorListView' component, 'Aim' icon, 'menu:pc:target:indicators' permission_code, 10 sort_no
  UNION ALL SELECT 'PC_TARGET', 'PC_TARGET_MONTHLY', '月度目标', '/target/monthly', 'target/TargetMonthlyView', 'Aim', 'menu:pc:target:monthly', 20
  UNION ALL SELECT 'PC_PROCESS', 'PC_PROCESS_PLANS', '工作计划', '/process/plans', 'process/WorkProcessView', 'List', 'menu:pc:process:plans', 10
  UNION ALL SELECT 'PC_PROCESS', 'PC_PROCESS_RESULTS', '工作结果', '/process/results', 'process/WorkProcessView', 'List', 'menu:pc:process:results', 20
  UNION ALL SELECT 'PC_PROCESS', 'PC_REPORT_DAILY', '日报', '/report/daily', 'report/ReportCenterView', 'Document', 'menu:pc:report:daily', 30
  UNION ALL SELECT 'PC_PROCESS', 'PC_REPORT_WEEKLY', '周报', '/report/weekly', 'report/ReportCenterView', 'Document', 'menu:pc:report:weekly', 40
  UNION ALL SELECT 'PC_EVALUATION', 'PC_EVALUATION_LIST', '评价', '/evaluation/evaluations', 'evaluation/EvaluationScoreView', 'Star', 'menu:pc:evaluation:list', 10
  UNION ALL SELECT 'PC_EVALUATION', 'PC_SCORE_LIST', '评分', '/evaluation/scores', 'evaluation/EvaluationScoreView', 'Star', 'menu:pc:score:list', 20
  UNION ALL SELECT 'PC_EVALUATION', 'PC_POINTS', '积分', '/evaluation/points', 'evaluation/EvaluationScoreView', 'Medal', 'menu:pc:points', 30
  UNION ALL SELECT 'PC_EVALUATION', 'PC_RANKING', '排行榜', '/ranking', 'evaluation/EvaluationScoreView', 'Trophy', 'menu:pc:ranking', 40
  UNION ALL SELECT 'PC_DASHBOARD', 'PC_DASHBOARD_ANALYTICS', '经营分析', '/analytics', 'DashboardView', 'DataAnalysis', 'menu:pc:dashboard:analytics', 10
  UNION ALL SELECT 'PC_DASHBOARD', 'PC_DIVISION_DIRECTOR', '事业部总监', '/division-director', 'division-director/DivisionDirectorOpsView', 'DataAnalysis', 'menu:pc:division-director', 20
  UNION ALL SELECT 'PC_FEISHU', 'PC_FEISHU_CONTACT_SYNC', '组织同步结果', '/feishu/contact-sync', 'feishu/FeishuContactSyncView', 'Connection', 'menu:pc:feishu:contact-sync', 10
  UNION ALL SELECT 'PC_SYSTEM', 'PC_SYSTEM_ORG', '组织管理', '/system/org', 'system/SystemAdminView', 'Setting', 'menu:pc:system:org', 10
  UNION ALL SELECT 'PC_SYSTEM', 'PC_SYSTEM_USERS', '人员管理', '/system/users', 'system/SystemAdminView', 'Setting', 'menu:pc:system:users', 20
  UNION ALL SELECT 'PC_SYSTEM', 'PC_SYSTEM_ROLES', '角色权限', '/system/roles', 'system/SystemAdminView', 'Setting', 'menu:pc:system:roles', 30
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

UPDATE `sys_role_menu` rm
JOIN `sys_role` r ON r.id = rm.role_id
JOIN `sys_menu` m ON m.id = rm.menu_id
SET rm.`is_deleted` = 1,
    rm.`update_time` = CURRENT_TIMESTAMP
WHERE r.`role_code` IN ('ROLE_SALES_DIRECTOR', 'ROLE_OFFICE_MANAGER', 'ROLE_DIVISION_DIRECTOR', 'ROLE_CHAIRMAN')
  AND m.`menu_code` IN (
    'WORKBENCH',
    'TARGET',
    'PROCESS',
    'EVALUATION',
    'DASHBOARD',
    'WORKFLOW',
    'FEISHU',
    'SYSTEM',
    'POINT',
    'PC_WORKBENCH',
    'PC_TARGET',
    'PC_TARGET_INDICATORS',
    'PC_TARGET_MONTHLY',
    'PC_PROCESS',
    'PC_PROCESS_PLANS',
    'PC_PROCESS_RESULTS',
    'PC_REPORT_DAILY',
    'PC_REPORT_WEEKLY',
    'PC_EVALUATION',
    'PC_EVALUATION_LIST',
    'PC_SCORE_LIST',
    'PC_POINTS',
    'PC_RANKING',
    'PC_DASHBOARD',
    'PC_DASHBOARD_ANALYTICS',
    'PC_DIVISION_DIRECTOR',
    'PC_WORKFLOW',
    'PC_FEISHU',
    'PC_FEISHU_CONTACT_SYNC',
    'PC_SYSTEM',
    'PC_SYSTEM_ORG',
    'PC_SYSTEM_USERS',
    'PC_SYSTEM_ROLES'
  );

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM `sys_role` r
JOIN `sys_menu` m ON m.is_deleted = 0
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_SALES_MANAGEMENT', 'ROLE_MARKETING_MANAGER')
  AND m.menu_code IN (
    'PC_WORKBENCH',
    'PC_TARGET',
    'PC_TARGET_INDICATORS',
    'PC_TARGET_MONTHLY',
    'PC_PROCESS',
    'PC_PROCESS_PLANS',
    'PC_PROCESS_RESULTS',
    'PC_REPORT_DAILY',
    'PC_REPORT_WEEKLY',
    'PC_EVALUATION',
    'PC_EVALUATION_LIST',
    'PC_SCORE_LIST',
    'PC_POINTS',
    'PC_RANKING',
    'PC_DASHBOARD',
    'PC_DASHBOARD_ANALYTICS',
    'PC_DIVISION_DIRECTOR',
    'PC_WORKFLOW',
    'PC_FEISHU',
    'PC_FEISHU_CONTACT_SYNC',
    'PC_SYSTEM',
    'PC_SYSTEM_ORG',
    'PC_SYSTEM_USERS',
    'PC_SYSTEM_ROLES'
  )
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM `sys_role` r
JOIN `sys_menu` m ON m.is_deleted = 0
WHERE r.role_code = 'ROLE_DIVISION_DIRECTOR'
  AND m.menu_code IN ('PC_DASHBOARD', 'PC_DIVISION_DIRECTOR')
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;
