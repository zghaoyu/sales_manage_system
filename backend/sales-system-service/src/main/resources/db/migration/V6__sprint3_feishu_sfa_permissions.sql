-- Sprint3 Feishu message and SFA adapter API permissions.
INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('AUTH_SFA_TOKEN_EXCHANGE', 'SFA token换取登录态', 'POST', '/api/v1/auth/sfa/token-exchange', 'api:auth:sfa-token-exchange', 1),
('INTEGRATION_FEISHU_MESSAGE_CARD_SEND', '发送飞书消息卡片', 'POST', '/api/v1/integration/feishu/message-card/send', 'api:integration-feishu:message-card-send', 1),
('MESSAGE_LIST', '查询站内消息', 'GET', '/api/v1/message/list', 'api:message:list', 1),
('MESSAGE_UNREAD_COUNT', '查询未读消息数', 'GET', '/api/v1/message/unread-count', 'api:message:unread-count', 1),
('SFA_CUSTOMER_LIST', '查询SFA客户', 'GET', '/api/v1/sfa/customers', 'api:sfa:customer-list', 1),
('SFA_STORE_LIST', '查询SFA门店', 'GET', '/api/v1/sfa/stores', 'api:sfa:store-list', 1),
('SFA_VISIT_LIST', '查询SFA拜访记录', 'GET', '/api/v1/sfa/visits', 'api:sfa:visit-list', 1),
('SFA_SALES_LIST', '查询SFA销量', 'GET', '/api/v1/sfa/sales', 'api:sfa:sales-list', 1),
('SFA_CUSTOMER_SYNC', '同步SFA客户', 'POST', '/api/v1/sfa/customers/sync', 'api:sfa:customer-sync', 1),
('SFA_VISIT_SYNC', '同步SFA拜访记录', 'POST', '/api/v1/sfa/visits/sync', 'api:sfa:visit-sync', 1)
ON DUPLICATE KEY UPDATE `api_name`=VALUES(`api_name`), `http_method`=VALUES(`http_method`), `api_path`=VALUES(`api_path`), `permission_code`=VALUES(`permission_code`), `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_SALES_MANAGEMENT')
  AND a.api_code IN (
    'INTEGRATION_FEISHU_MESSAGE_CARD_SEND',
    'MESSAGE_LIST',
    'MESSAGE_UNREAD_COUNT',
    'SFA_CUSTOMER_LIST',
    'SFA_STORE_LIST',
    'SFA_VISIT_LIST',
    'SFA_SALES_LIST',
    'SFA_CUSTOMER_SYNC',
    'SFA_VISIT_SYNC'
  )
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_DIVISION_DIRECTOR', 'ROLE_OFFICE_MANAGER', 'ROLE_SALES_DIRECTOR')
  AND a.api_code IN (
    'MESSAGE_LIST',
    'MESSAGE_UNREAD_COUNT',
    'SFA_CUSTOMER_LIST',
    'SFA_STORE_LIST',
    'SFA_VISIT_LIST',
    'SFA_SALES_LIST'
  )
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;
