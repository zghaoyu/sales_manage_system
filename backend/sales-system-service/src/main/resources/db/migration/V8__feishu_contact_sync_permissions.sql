-- Feishu contact sync API permissions for pre-production real integration.
INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('ORG_FEISHU_CONFIG_STATUS', '查询飞书通讯录同步配置状态', 'GET', '/api/v1/org/feishu/config-status', 'api:org:feishu-config-status', 1),
('ORG_FEISHU_SYNC_FROM_OPENAPI', '从飞书开放平台同步通讯录', 'POST', '/api/v1/org/feishu/sync-from-openapi', 'api:org:feishu-sync-from-openapi', 1)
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
  AND a.api_code IN ('ORG_FEISHU_CONFIG_STATUS', 'ORG_FEISHU_SYNC_FROM_OPENAPI')
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;
