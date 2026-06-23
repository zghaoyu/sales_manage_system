-- Weekly report read permission for sales admin web UAT.
INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('PROCESS_WEEKLY_REPORT_MY_LIST', '查询周报列表', 'GET', '/api/v1/weekly-report/my-list', 'api:process:weekly-report-my-list', 1)
ON DUPLICATE KEY UPDATE
  `api_name`=VALUES(`api_name`),
  `http_method`=VALUES(`http_method`),
  `api_path`=VALUES(`api_path`),
  `permission_code`=VALUES(`permission_code`),
  `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_SALES_MANAGEMENT')
  AND a.api_code = 'PROCESS_WEEKLY_REPORT_MY_LIST'
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;
