-- Marketing management role and MARKETING data scope.
-- Keep ROLE_SALES_MANAGEMENT as a compatibility alias for existing users and menus.

INSERT INTO `sys_role` (`role_code`, `role_name`, `role_type`, `data_scope`, `role_status`, `remark`)
VALUES ('ROLE_MARKETING_MANAGER', '营销管理部', 3, 6, 1, '营销管理部查看全量销售过程数据，写操作按接口权限单独授权')
ON DUPLICATE KEY UPDATE
  `role_name`=VALUES(`role_name`),
  `data_scope`=VALUES(`data_scope`),
  `role_status`=VALUES(`role_status`),
  `remark`=VALUES(`remark`),
  `is_deleted`=0,
  `update_time`=CURRENT_TIMESTAMP;

UPDATE `sys_role`
SET `role_name`='营销管理部（兼容旧销售管理部）',
    `data_scope`=6,
    `remark`='兼容历史ROLE_SALES_MANAGEMENT编码；业务名称统一为营销管理部',
    `update_time`=CURRENT_TIMESTAMP
WHERE `role_code`='ROLE_SALES_MANAGEMENT'
  AND `is_deleted`=0;

UPDATE `sys_user`
SET `username`='营销管理部负责人',
    `update_time`=CURRENT_TIMESTAMP
WHERE `employee_no`='SM001'
  AND `username`='销售管理部负责人'
  AND `is_deleted`=0;

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM `sys_role` r
JOIN `sys_menu` m
WHERE r.role_code IN ('ROLE_MARKETING_MANAGER', 'ROLE_SALES_MANAGEMENT')
  AND m.is_deleted = 0
  AND m.menu_status = 1
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_MARKETING_MANAGER')
  AND a.is_deleted = 0
  AND a.api_status = 1
  AND (
    a.api_code LIKE 'AUTH_%'
    OR a.api_code LIKE 'ORG_%'
    OR a.api_code LIKE 'TARGET_%'
    OR a.api_code LIKE 'DASHBOARD_%'
    OR a.api_code LIKE 'RANKING_%'
    OR a.api_code LIKE 'DIVISION_DIRECTOR_%'
    OR a.api_code IN (
      'SYSTEM_MENU_TREE',
      'SYSTEM_MENU_CURRENT',
      'SYSTEM_API_PERMISSION_LIST',
      'SYSTEM_CONFIG_LIST',
      'SYSTEM_DICT_LIST',
      'SYSTEM_USER_DATA_SCOPE',
      'SYSTEM_ASSIGN_USER_DATA_SCOPE',
      'SYSTEM_ROLE_MENUS',
      'SYSTEM_ROLE_APIS',
      'SYSTEM_ROLE_ASSIGN_MENUS',
      'SYSTEM_ROLE_ASSIGN_APIS',
      'SYSTEM_ROLE_ASSIGN_DATA_SCOPE',
      'ORG_FEISHU_CONFIG_STATUS',
      'ORG_FEISHU_SYNC_FROM_OPENAPI'
    )
    OR a.http_method = 'GET'
  )
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;
