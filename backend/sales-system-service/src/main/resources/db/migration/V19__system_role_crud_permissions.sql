-- 系统后台角色管理 CRUD 权限登记。
INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('SYSTEM_ROLE_SAVE', '保存角色', 'POST', '/api/v1/role/save', 'api:system:role-save', 1),
('SYSTEM_ROLE_DELETE', '删除角色', 'DELETE', '/api/v1/role/delete/{id}', 'api:system:role-delete', 1)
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
  AND a.api_code IN ('SYSTEM_ROLE_SAVE','SYSTEM_ROLE_DELETE')
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;
