-- Mobile division director MVP read endpoints.
-- These APIs back the H5 division director home/offices/targets/profile flow.

INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('MOBILE_DIVISION_OFFICES', '事业部总监办事处列表', 'GET', '/api/v1/mobile/division/offices', 'api:mobile-division:offices', 1),
('MOBILE_DIVISION_MANAGERS', '事业部总监办事处经理列表', 'GET', '/api/v1/mobile/division/managers', 'api:mobile-division:managers', 1),
('MOBILE_DIVISION_SALES_DIRECTORS', '事业部总监销售主任列表', 'GET', '/api/v1/mobile/division/sales-directors', 'api:mobile-division:sales-directors', 1),
('MOBILE_DIVISION_DAILY_REPORTS', '事业部总监日报列表', 'GET', '/api/v1/mobile/division/daily-reports', 'api:mobile-division:daily-reports', 1),
('MOBILE_DIVISION_WEEKLY_REPORTS', '事业部总监周报列表', 'GET', '/api/v1/mobile/division/weekly-reports', 'api:mobile-division:weekly-reports', 1)
ON DUPLICATE KEY UPDATE
  `api_name` = VALUES(`api_name`),
  `http_method` = VALUES(`http_method`),
  `api_path` = VALUES(`api_path`),
  `permission_code` = VALUES(`permission_code`),
  `api_status` = VALUES(`api_status`),
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_MARKETING_MANAGER', 'ROLE_SALES_MANAGEMENT', 'ROLE_DIVISION_DIRECTOR')
  AND a.api_code IN (
    'MOBILE_DIVISION_OFFICES',
    'MOBILE_DIVISION_MANAGERS',
    'MOBILE_DIVISION_SALES_DIRECTORS',
    'MOBILE_DIVISION_DAILY_REPORTS',
    'MOBILE_DIVISION_WEEKLY_REPORTS'
  )
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

UPDATE `sys_menu`
SET `menu_name` = CASE `menu_code`
    WHEN 'MOBILE_DD_OFFICE_MANAGEMENT' THEN '办事处'
    WHEN 'MOBILE_DD_DIVISION_TARGET' THEN '目标'
    ELSE `menu_name`
  END,
  `visible` = CASE
    WHEN `menu_code` IN (
      'MOBILE_DD_HOME',
      'MOBILE_DD_OFFICE_MANAGEMENT',
      'MOBILE_DD_DIVISION_TARGET'
    ) THEN 1
    WHEN `menu_code` IN (
      'MOBILE_DD_MANAGER_MANAGEMENT',
      'MOBILE_DD_SALES_DIRECTOR_MANAGEMENT',
      'MOBILE_DD_PROJECT_MANAGEMENT',
      'MOBILE_DD_TARGET_MANAGEMENT',
      'MOBILE_DD_APPROVAL_CENTER',
      'MOBILE_DD_BUSINESS_ANALYSIS'
    ) THEN 0
    ELSE `visible`
  END,
  `update_time` = CURRENT_TIMESTAMP
WHERE `menu_code` IN (
  'MOBILE_DD_HOME',
  'MOBILE_DD_OFFICE_MANAGEMENT',
  'MOBILE_DD_DIVISION_TARGET',
  'MOBILE_DD_MANAGER_MANAGEMENT',
  'MOBILE_DD_SALES_DIRECTOR_MANAGEMENT',
  'MOBILE_DD_PROJECT_MANAGEMENT',
  'MOBILE_DD_TARGET_MANAGEMENT',
  'MOBILE_DD_APPROVAL_CENTER',
  'MOBILE_DD_BUSINESS_ANALYSIS'
);
