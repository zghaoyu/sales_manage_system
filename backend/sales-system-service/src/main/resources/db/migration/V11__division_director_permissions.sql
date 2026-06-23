-- Division director minimal PC/H5 read APIs.
INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('DIVISION_DIRECTOR_H5_DASHBOARD', '事业部总监总览', 'GET', '/api/v1/division-director/h5-dashboard', 'api:division-director:h5-dashboard', 1),
('DIVISION_DIRECTOR_OFFICE_RANKING', '事业部办事处排行', 'GET', '/api/v1/division-director/office-ranking', 'api:division-director:office-ranking', 1)
ON DUPLICATE KEY UPDATE
  `api_name`=VALUES(`api_name`),
  `http_method`=VALUES(`http_method`),
  `api_path`=VALUES(`api_path`),
  `permission_code`=VALUES(`permission_code`),
  `api_status`=VALUES(`api_status`),
  `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_SALES_MANAGEMENT', 'ROLE_DIVISION_DIRECTOR')
  AND a.api_code IN ('DIVISION_DIRECTOR_H5_DASHBOARD', 'DIVISION_DIRECTOR_OFFICE_RANKING')
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;
