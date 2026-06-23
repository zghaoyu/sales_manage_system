CREATE TABLE IF NOT EXISTS `ai_call_audit` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `trace_id` VARCHAR(64) NOT NULL COMMENT 'TraceId',
  `scene_type` VARCHAR(64) NOT NULL COMMENT 'AI场景类型',
  `user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '调用用户ID',
  `data_scope` VARCHAR(32) NOT NULL DEFAULT 'SELF' COMMENT '数据权限范围',
  `model_name` VARCHAR(128) NOT NULL DEFAULT 'MOCK_MODEL' COMMENT '模型名称',
  `prompt_text` TEXT DEFAULT NULL COMMENT 'Prompt文本',
  `input_text` LONGTEXT DEFAULT NULL COMMENT '输入文本',
  `output_text` LONGTEXT DEFAULT NULL COMMENT '输出文本',
  `prompt_tokens` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT 'Prompt Token',
  `completion_tokens` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT 'Completion Token',
  `cost_amount` DECIMAL(12,6) NOT NULL DEFAULT 0 COMMENT '调用成本',
  `mock_flag` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否Mock：0=否，1=是',
  `create_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人用户ID',
  `update_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '最后修改人用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `version` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `is_deleted` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除：0=未删，1=已删',
  PRIMARY KEY (`id`),
  KEY `idx_trace_id` (`trace_id`),
  KEY `idx_scene_user` (`scene_type`, `user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI调用审计表';

INSERT INTO sys_api_permission (api_code, api_name, http_method, api_path, permission_code, api_status)
VALUES
('AI_TOOL_LIST', 'AI Tool列表', 'GET', '/api/v1/ai/tools', 'api:ai:tool-list', 1),
('AI_TOOL_INVOKE', 'AI Tool调用', 'POST', '/api/v1/ai/tools/invoke', 'api:ai:tool-invoke', 1),
('AI_RAG_SEARCH', 'AI RAG检索', 'POST', '/api/v1/ai/rag/search', 'api:ai:rag-search', 1),
('AI_NL2SQL_QUERY', 'AI NL2SQL问数', 'POST', '/api/v1/ai/nl2sql/query', 'api:ai:nl2sql-query', 1),
('AI_CALL_AUDIT_LIST', 'AI调用审计列表', 'GET', '/api/v1/ai/audit/list', 'api:ai:audit-list', 1),
('AI_CHAIRMAN_OVERVIEW', 'AI董事长概览', 'GET', '/api/v1/ai/chairman/overview', 'api:ai:chairman-overview', 1)
ON DUPLICATE KEY UPDATE
api_name = VALUES(api_name),
http_method = VALUES(http_method),
api_path = VALUES(api_path),
permission_code = VALUES(permission_code),
api_status = VALUES(api_status);

INSERT INTO sys_role_api (role_id, api_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_api_permission p ON p.permission_code IN (
  'api:ai:tool-list',
  'api:ai:tool-invoke',
  'api:ai:rag-search',
  'api:ai:nl2sql-query',
  'api:ai:audit-list',
  'api:ai:chairman-overview',
  'api:ppt-generation:create',
  'api:ppt-generation:detail',
  'api:ppt-generation:list',
  'api:ppt-generation:download',
  'api:ppt-generation:preview'
)
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_SALES_MANAGEMENT')
ON DUPLICATE KEY UPDATE update_time = CURRENT_TIMESTAMP;
