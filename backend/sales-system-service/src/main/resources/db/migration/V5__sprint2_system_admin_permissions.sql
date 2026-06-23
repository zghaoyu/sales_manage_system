-- Sprint2 system admin API permissions: menu, api permission, config and dictionary management.
INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('SYSTEM_MENU_TREE', '查询菜单树', 'GET', '/api/v1/menu/tree', 'api:system:menu-tree', 1),
('SYSTEM_MENU_CURRENT', '查询当前用户菜单', 'GET', '/api/v1/menu/current', 'api:system:menu-current', 1),
('SYSTEM_MENU_SAVE', '保存菜单', 'POST', '/api/v1/menu/save', 'api:system:menu-save', 1),
('SYSTEM_MENU_DELETE', '删除菜单', 'DELETE', '/api/v1/menu/delete/{id}', 'api:system:menu-delete', 1),
('SYSTEM_API_PERMISSION_LIST', '查询接口权限', 'GET', '/api/v1/api-permission/list', 'api:system:api-permission-list', 1),
('SYSTEM_API_PERMISSION_SAVE', '保存接口权限', 'POST', '/api/v1/api-permission/save', 'api:system:api-permission-save', 1),
('SYSTEM_API_PERMISSION_DELETE', '删除接口权限', 'DELETE', '/api/v1/api-permission/delete/{id}', 'api:system:api-permission-delete', 1),
('SYSTEM_CONFIG_LIST', '查询系统参数', 'GET', '/api/v1/config/list', 'api:system:config-list', 1),
('SYSTEM_CONFIG_BY_KEY', '查询系统参数', 'GET', '/api/v1/config/by-key', 'api:system:config-by-key', 1),
('SYSTEM_CONFIG_SAVE', '保存系统参数', 'POST', '/api/v1/config/save', 'api:system:config-save', 1),
('SYSTEM_CONFIG_DELETE', '删除系统参数', 'DELETE', '/api/v1/config/delete/{id}', 'api:system:config-delete', 1),
('SYSTEM_DICT_LIST', '查询字典项', 'GET', '/api/v1/dict/list', 'api:system:dict-list', 1),
('SYSTEM_DICT_ITEM_SAVE', '保存字典项', 'POST', '/api/v1/dict-item/save', 'api:system:dict-item-save', 1),
('SYSTEM_DICT_ITEM_DELETE', '删除字典项', 'DELETE', '/api/v1/dict-item/delete/{id}', 'api:system:dict-item-delete', 1)
ON DUPLICATE KEY UPDATE `api_name`=VALUES(`api_name`), `http_method`=VALUES(`http_method`), `api_path`=VALUES(`api_path`), `permission_code`=VALUES(`permission_code`), `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_SALES_MANAGEMENT')
  AND a.api_code IN (
    'SYSTEM_MENU_TREE',
    'SYSTEM_MENU_CURRENT',
    'SYSTEM_MENU_SAVE',
    'SYSTEM_MENU_DELETE',
    'SYSTEM_API_PERMISSION_LIST',
    'SYSTEM_API_PERMISSION_SAVE',
    'SYSTEM_API_PERMISSION_DELETE',
    'SYSTEM_CONFIG_LIST',
    'SYSTEM_CONFIG_BY_KEY',
    'SYSTEM_CONFIG_SAVE',
    'SYSTEM_CONFIG_DELETE',
    'SYSTEM_DICT_LIST',
    'SYSTEM_DICT_ITEM_SAVE',
    'SYSTEM_DICT_ITEM_DELETE'
  )
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;
