-- Sprint A permission hardening: role authorization APIs and CUSTOM data scope storage.
CREATE TABLE IF NOT EXISTS `sys_data_scope` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
  `scope_type` TINYINT UNSIGNED NOT NULL COMMENT '范围类型：1=部门，2=用户',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，scope_type=1时生效',
  `user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '用户ID，scope_type=2时生效',
  `create_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人用户ID',
  `update_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '最后修改人用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `version` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `is_deleted` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除：0=未删，1=已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_scope_target` (`role_id`, `scope_type`, `dept_id`, `user_id`),
  KEY `idx_scope_dept` (`scope_type`, `dept_id`),
  KEY `idx_scope_user` (`scope_type`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色自定义数据权限表';

INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('SYSTEM_ROLE_MENUS', '查询角色菜单授权', 'GET', '/api/v1/role/{id}/menus', 'api:system:role-menus', 1),
('SYSTEM_ROLE_ASSIGN_MENUS', '配置角色菜单授权', 'POST', '/api/v1/role/assign-menus', 'api:system:role-assign-menus', 1),
('SYSTEM_ROLE_APIS', '查询角色接口授权', 'GET', '/api/v1/role/{id}/apis', 'api:system:role-apis', 1),
('SYSTEM_ROLE_ASSIGN_APIS', '配置角色接口授权', 'POST', '/api/v1/role/assign-apis', 'api:system:role-assign-apis', 1),
('SYSTEM_ROLE_ASSIGN_DATA_SCOPE', '配置角色数据权限', 'POST', '/api/v1/role/assign-data-scope', 'api:system:role-assign-data-scope', 1)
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
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_SALES_MANAGEMENT')
  AND a.api_code IN (
    'SYSTEM_ROLE_MENUS',
    'SYSTEM_ROLE_ASSIGN_MENUS',
    'SYSTEM_ROLE_APIS',
    'SYSTEM_ROLE_ASSIGN_APIS',
    'SYSTEM_ROLE_ASSIGN_DATA_SCOPE'
  )
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;
