-- Ensure sales directors can submit work plan changes and daily reports.
-- WHY: Mobile sales director write flows are protected by these API permissions.

INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('PROCESS_WORK_PLAN_CHANGE_APPLY', '提交工作计划变更申请', 'POST', '/api/v1/work-plan/change/apply', 'api:process:work-plan-change-apply', 1),
('PROCESS_DAILY_REPORT_SAVE', '保存日报', 'POST', '/api/v1/daily-report/save', 'api:process:daily-report-save', 1)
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
WHERE r.role_code = 'ROLE_SALES_DIRECTOR'
  AND a.permission_code IN (
    'api:process:work-plan-change-apply',
    'api:process:daily-report-save'
  )
  AND r.is_deleted = 0
  AND a.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;
