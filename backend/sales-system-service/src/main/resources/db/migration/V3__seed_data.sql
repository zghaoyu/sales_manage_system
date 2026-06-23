-- =====================================================
-- 销售过程有效性管理平台
-- Docker初始化种子数据 V1.2
-- 说明：基于 sql/init/04_seed_data_v1_2.sql 修正 sys_config 字段名，并补充一期菜单、接口、同步任务。
-- =====================================================

SET NAMES utf8mb4;

-- 业务用途：初始化系统固定角色，用于登录后角色识别、菜单授权、接口授权和数据范围判断。
-- 数据来源：AGENTSV5.0 角色约定、第7部分数据库ER、一期MVP角色边界；ROLE_SALES_DIRECTOR 保持“销售主任”历史映射命名。
-- 更新频率：安装初始化写入，角色编码上线后不应修改；角色名称和数据范围仅由系统管理员低频调整。
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `role_type`, `data_scope`, `role_status`, `remark`)
VALUES
(1, 'ROLE_ADMIN', '系统管理员', 1, 4, 1, '拥有系统全部权限'),
(2, 'ROLE_CHAIRMAN', '董事长', 3, 4, 1, '董事长驾驶舱权限'),
(3, 'ROLE_SALES_MANAGEMENT', '销售管理部', 3, 4, 1, '销售管理部监督权限'),
(4, 'ROLE_DIVISION_DIRECTOR', '事业部总监', 3, 3, 1, '事业部经营权限'),
(5, 'ROLE_OFFICE_MANAGER', '办事处经理', 3, 2, 1, '办事处管理权限'),
(6, 'ROLE_SALES_DIRECTOR', '销售主任', 2, 1, 1, '销售主任填报权限')
ON DUPLICATE KEY UPDATE `role_name`=VALUES(`role_name`), `data_scope`=VALUES(`data_scope`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化集团、事业部、办事处样例组织，支撑组织树、数据权限和目标归属查询。
-- 数据来源：第7部分数据库ER、一期动力火车试点组织样例；正式上线由HR/飞书组织同步替换或增量维护。
-- 更新频率：安装初始化写入；组织变更由HR/飞书同步任务按需更新，建议每30分钟或人工触发同步。
INSERT INTO `sys_dept` (`id`, `dept_code`, `dept_name`, `parent_id`, `dept_type`, `leader_user_id`, `sort_no`, `dept_status`)
VALUES
(1, 'GROUP_XIANJIN', '仙津集团', 0, 1, 0, 1, 1),
(10, 'DIV_NIGHT_01', '夜经济事业一部', 1, 2, 0, 10, 1),
(20, 'DIV_NIGHT_02', '夜经济事业二部', 1, 2, 0, 20, 1),
(100, 'OFFICE_FOSHAN', '佛山办事处', 10, 3, 0, 100, 1),
(101, 'OFFICE_GUANGZHOU', '广州办事处', 10, 3, 0, 101, 1)
ON DUPLICATE KEY UPDATE `dept_name`=VALUES(`dept_name`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化可登录样例账号，支撑auth/org/target/gateway冒烟测试和演示环境联调。
-- 数据来源：第7部分数据库ER、飞书PRD手机号验证码登录要求；手机号为本地演示数据，不来自生产HR。
-- 更新频率：安装初始化写入；生产环境由HR/飞书组织用户同步任务维护，建议每30分钟同步。
INSERT INTO `sys_user` (`id`, `employee_no`, `username`, `mobile`, `dept_id`, `division_id`, `office_id`, `manager_user_id`, `user_status`)
VALUES
(1, 'ADMIN001', '系统管理员', '13800000001', 1, 0, 0, 0, 1),
(2, 'CHAIRMAN001', '董事长', '13800000002', 1, 0, 0, 0, 1),
(3, 'SM001', '销售管理部负责人', '13800000003', 1, 0, 0, 2, 1),
(4, 'DD001', '事业一部总监', '13800000004', 10, 10, 0, 3, 1),
(5, 'OM001', '佛山办事处经理', '13800000005', 100, 10, 100, 4, 1),
(6, 'SD001', '销售主任张三', '13800000006', 100, 10, 100, 5, 1)
ON DUPLICATE KEY UPDATE `username`=VALUES(`username`), `dept_id`=VALUES(`dept_id`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：绑定样例用户和基础角色，保证每类端侧角色都能完成登录与权限验证。
-- 数据来源：一期MVP角色样例矩阵；关联字段采用软外键，依赖sys_user/sys_role已初始化。
-- 更新频率：安装初始化写入；正式授权由权限管理后台人工调整，低频更新。
INSERT INTO `sys_user_role` (`user_id`, `role_id`)
VALUES (1,1),(2,2),(3,3),(4,4),(5,5),(6,6)
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化PC Web后台一级菜单，支撑前端动态菜单和角色菜单授权。
-- 数据来源：系统后台PRD、UI规范、飞书/审批/目标/看板一期模块边界。
-- 更新频率：安装初始化写入；菜单结构随版本发布变更，禁止运行时高频变更。
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_code`, `menu_name`, `menu_type`, `path`, `component`, `icon`, `permission_code`, `sort_no`, `visible`, `menu_status`)
VALUES
(1, 0, 'WORKBENCH', '首页', 1, '/workbench', 'Layout', 'HomeFilled', 'menu:workbench', 10, 1, 1),
(2, 0, 'TARGET', '目标管理', 1, '/target', 'Layout', 'Aim', 'menu:target', 20, 1, 1),
(3, 0, 'PROCESS', '工作过程', 1, '/process', 'Layout', 'List', 'menu:process', 30, 1, 1),
(4, 0, 'EVALUATION', '评价评分', 1, '/evaluation', 'Layout', 'Star', 'menu:evaluation', 40, 1, 1),
(5, 0, 'DASHBOARD', '分析看板', 1, '/dashboard', 'Layout', 'DataAnalysis', 'menu:dashboard', 50, 1, 1),
(6, 0, 'WORKFLOW', '审批中心', 1, '/workflow', 'Layout', 'Operation', 'menu:workflow', 60, 1, 1),
(7, 0, 'FEISHU', '飞书集成', 1, '/feishu', 'Layout', 'Connection', 'menu:feishu', 70, 1, 1),
(8, 0, 'SYSTEM', '系统管理', 1, '/system', 'Layout', 'Setting', 'menu:system', 80, 1, 1)
ON DUPLICATE KEY UPDATE `menu_name`=VALUES(`menu_name`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：给所有样例角色授予一级菜单，保证MVP阶段PC Web联调不被菜单授权阻塞。
-- 数据来源：一期MVP临时授权策略；细粒度菜单权限在系统管理模块开发后收敛。
-- 更新频率：安装初始化写入；正式授权由角色权限配置页面低频维护。
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM `sys_role` r
JOIN `sys_menu` m
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_SALES_MANAGEMENT', 'ROLE_DIVISION_DIRECTOR', 'ROLE_OFFICE_MANAGER', 'ROLE_CHAIRMAN', 'ROLE_SALES_DIRECTOR')
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化接口权限编码，支撑网关鉴权、角色授权、Knife4j接口文档和第11部分API清单对齐。
-- 数据来源：第11部分API接口设计V1.1/V1.2、已落地auth/org/target接口、飞书审批日历知识库补充清单、AI Agent设计。
-- 更新频率：每次新增或调整后端API时同步追加；接口路径稳定后不应改api_code。
INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('AUTH_FEISHU_LOGIN', '飞书免登', 'POST', '/api/v1/auth/feishu/login', 'api:auth:feishu-login', 1),
('AUTH_SMS_SEND_CODE', '发送手机号验证码', 'POST', '/api/v1/auth/sms/send-code', 'api:auth:sms-send-code', 1),
('AUTH_SMS_LOGIN', '手机号验证码登录', 'POST', '/api/v1/auth/sms/login', 'api:auth:sms-login', 1),
('AUTH_REFRESH_TOKEN', '刷新登录态', 'POST', '/api/v1/auth/refresh-token', 'api:auth:refresh-token', 1),
('AUTH_CURRENT_USER', '查询当前用户', 'GET', '/api/v1/auth/current-user', 'api:auth:current-user', 1),
('AUTH_PERMISSION_SUMMARY', '查询权限摘要', 'GET', '/api/v1/auth/permission-summary', 'api:auth:permission-summary', 1),
('AUTH_LOGOUT', '退出登录', 'POST', '/api/v1/auth/logout', 'api:auth:logout', 1),
('ORG_CURRENT_USER', '查询当前用户组织信息', 'GET', '/api/v1/org/users/current', 'api:org:user-current', 1),
('ORG_USER_DETAIL', '查询用户详情', 'GET', '/api/v1/org/users/{id}', 'api:org:user-detail', 1),
('ORG_USER_LIST', '查询用户列表', 'GET', '/api/v1/org/users', 'api:org:user-list', 1),
('ORG_DEPT_TREE', '查询部门树', 'GET', '/api/v1/org/depts/tree', 'api:org:dept-tree', 1),
('ORG_ROLE_LIST', '查询角色列表', 'GET', '/api/v1/org/roles', 'api:org:role-list', 1),
('INDICATOR_CATEGORY_TREE', '查询指标分类树', 'GET', '/api/v1/indicator/category/tree', 'api:indicator:category-tree', 1),
('INDICATOR_LIST', '查询指标列表', 'GET', '/api/v1/indicator/list', 'api:indicator:list', 1),
('TARGET_INDICATOR_CATEGORY_TREE', '查询指标分类树', 'GET', '/api/v1/target/indicator-categories', 'api:target:indicator-category-tree', 1),
('TARGET_INDICATOR_LIST', '查询指标列表', 'GET', '/api/v1/target/indicators', 'api:target:indicator-list', 1),
('TARGET_INDICATOR_DETAIL', '查询指标详情', 'GET', '/api/v1/target/indicators/{id}', 'api:target:indicator-detail', 1),
('TARGET_PERIOD_LIST', '查询目标周期列表', 'GET', '/api/v1/target/periods', 'api:target:period-list', 1),
('TARGET_MONTHLY_LIST', '查询月度目标列表', 'GET', '/api/v1/target/monthly', 'api:target:monthly-list', 1),
('TARGET_MONTHLY_LIST_COMPAT', '查询月度目标列表', 'GET', '/api/v1/target/monthly/list', 'api:target:monthly-list-compat', 1),
('TARGET_MONTHLY_MY', '查询我的月度目标', 'GET', '/api/v1/target/monthly/my', 'api:target:monthly-my', 1),
('TARGET_MONTHLY_DETAIL', '查询月度目标详情', 'GET', '/api/v1/target/monthly/{id}', 'api:target:monthly-detail', 1),
('PROCESS_WORK_PLAN_MY_LIST', '查询我的工作计划', 'GET', '/api/v1/work-plan/my-list', 'api:process:work-plan-my-list', 1),
('PROCESS_WORK_RESULT_MY_LIST', '查询我的工作结果', 'GET', '/api/v1/work-result/my-list', 'api:process:work-result-my-list', 1),
('PROCESS_DAILY_REPORT_MY_LIST', '查询我的日报', 'GET', '/api/v1/daily-report/my-list', 'api:process:daily-report-my-list', 1),
('EVALUATION_MY_LIST', '查询我的评价', 'GET', '/api/v1/evaluation/my-list', 'api:evaluation:my-list', 1),
('EVALUATION_SCORE_MY', '查询我的评分', 'GET', '/api/v1/score/my', 'api:evaluation:score-my', 1),
('APPROVAL_FLOW_CONFIG_LIST', '审批流配置列表', 'GET', '/api/v1/approval-flow/config/list', 'api:approval-flow:config-list', 1),
('APPROVAL_FLOW_CONFIG_CREATE', '新增审批流配置', 'POST', '/api/v1/approval-flow/config/create', 'api:approval-flow:config-create', 1),
('APPROVAL_FLOW_CONFIG_UPDATE', '修改审批流配置', 'PUT', '/api/v1/approval-flow/config/update', 'api:approval-flow:config-update', 1),
('APPROVAL_FLOW_CONFIG_STATUS', '启停审批流配置', 'PUT', '/api/v1/approval-flow/config/status', 'api:approval-flow:config-status', 1),
('APPROVAL_INSTANCE_START', '发起通用审批实例', 'POST', '/api/v1/approval/instance/start', 'api:approval:instance-start', 1),
('APPROVAL_TASK_MY_PENDING', '我的待办审批', 'GET', '/api/v1/approval/task/my-pending', 'api:approval:task-my-pending', 1),
('APPROVAL_TASK_MY_DONE', '我的已办审批', 'GET', '/api/v1/approval/task/my-done', 'api:approval:task-my-done', 1),
('APPROVAL_INSTANCE_DETAIL', '审批实例详情', 'GET', '/api/v1/approval/instance/{id}', 'api:approval:instance-detail', 1),
('APPROVAL_TASK_HANDLE', '审批处理', 'POST', '/api/v1/approval/task/handle', 'api:approval:task-handle', 1),
('INDICATOR_ACTUAL_LIST', '指标实际值列表', 'GET', '/api/v1/indicator-actual/list', 'api:indicator-actual:list', 1),
('INDICATOR_ACTUAL_SAVE', '手动录入指标实际值', 'POST', '/api/v1/indicator-actual/save', 'api:indicator-actual:save', 1),
('INDICATOR_ACTUAL_SYNC_BI', '从BI同步指标实际值', 'POST', '/api/v1/indicator-actual/sync-bi', 'api:indicator-actual:sync-bi', 1),
('INDICATOR_ACTUAL_SYNC_DISTRIBUTION', '从分销系统同步实际值', 'POST', '/api/v1/indicator-actual/sync-distribution', 'api:indicator-actual:sync-distribution', 1),
('DASHBOARD_SNAPSHOT_REFRESH', '刷新看板指标快照', 'POST', '/api/v1/dashboard/snapshot/refresh', 'api:dashboard:snapshot-refresh', 1),
('DASHBOARD_SNAPSHOT_LIST', '查询看板指标快照', 'GET', '/api/v1/dashboard/snapshot/list', 'api:dashboard:snapshot-list', 1),
('RANKING_SNAPSHOT_REFRESH', '刷新排行榜快照', 'POST', '/api/v1/ranking/snapshot/refresh', 'api:ranking:snapshot-refresh', 1),
('AI_AGENT_LIST', 'AI Agent列表', 'GET', '/api/v1/ai-agent/list', 'api:ai-agent:list', 1),
('AI_AGENT_DETAIL', 'AI Agent详情', 'GET', '/api/v1/ai-agent/{id}', 'api:ai-agent:detail', 1),
('AI_AGENT_CREATE', '新增AI Agent', 'POST', '/api/v1/ai-agent/create', 'api:ai-agent:create', 1),
('AI_AGENT_UPDATE', '修改AI Agent', 'PUT', '/api/v1/ai-agent/update', 'api:ai-agent:update', 1),
('AI_AGENT_STATUS', '启停AI Agent', 'PUT', '/api/v1/ai-agent/status', 'api:ai-agent:status', 1),
('AI_SKILL_LIST', 'AI Skill列表', 'GET', '/api/v1/ai-skill/list', 'api:ai-skill:list', 1),
('AI_SKILL_CREATE', '新增AI Skill', 'POST', '/api/v1/ai-skill/create', 'api:ai-skill:create', 1),
('AI_SKILL_UPDATE', '修改AI Skill', 'PUT', '/api/v1/ai-skill/update', 'api:ai-skill:update', 1),
('AI_PROMPT_TEMPLATE_LIST', 'AI Prompt模板列表', 'GET', '/api/v1/ai-prompt-template/list', 'api:ai-prompt-template:list', 1),
('AI_PROMPT_TEMPLATE_DETAIL', 'AI Prompt模板详情', 'GET', '/api/v1/ai-prompt-template/{id}', 'api:ai-prompt-template:detail', 1),
('AI_PROMPT_TEMPLATE_CREATE', '新增AI Prompt模板', 'POST', '/api/v1/ai-prompt-template/create', 'api:ai-prompt-template:create', 1),
('AI_PROMPT_TEMPLATE_UPDATE', '修改AI Prompt模板', 'PUT', '/api/v1/ai-prompt-template/update', 'api:ai-prompt-template:update', 1),
('AI_PROMPT_TEMPLATE_TEST', '测试AI Prompt模板', 'POST', '/api/v1/ai-prompt-template/test', 'api:ai-prompt-template:test', 1),
('AI_MODEL_CONFIG_LIST', 'AI模型配置列表', 'GET', '/api/v1/ai-model-config/list', 'api:ai-model-config:list', 1),
('AI_MODEL_CONFIG_CREATE', '新增AI模型配置', 'POST', '/api/v1/ai-model-config/create', 'api:ai-model-config:create', 1),
('AI_MODEL_CONFIG_UPDATE', '修改AI模型配置', 'PUT', '/api/v1/ai-model-config/update', 'api:ai-model-config:update', 1),
('AI_MODEL_CONFIG_TEST_CONNECTION', '测试AI模型连接', 'POST', '/api/v1/ai-model-config/test-connection', 'api:ai-model-config:test-connection', 1),
('AI_SCORE_RULE_LIST', 'AI评分规则列表', 'GET', '/api/v1/ai-score-rule/list', 'api:ai-score-rule:list', 1),
('AI_SCORE_RULE_CREATE', '新增AI评分规则', 'POST', '/api/v1/ai-score-rule/create', 'api:ai-score-rule:create', 1),
('AI_SCORE_RULE_UPDATE', '修改AI评分规则', 'PUT', '/api/v1/ai-score-rule/update', 'api:ai-score-rule:update', 1),
('PPT_GENERATION_CREATE', '创建PPT生成任务', 'POST', '/api/v1/ppt-generation/create', 'api:ppt-generation:create', 1),
('PPT_GENERATION_DETAIL', '查询PPT生成任务详情', 'GET', '/api/v1/ppt-generation/{id}', 'api:ppt-generation:detail', 1),
('PPT_GENERATION_LIST', '查询PPT生成记录', 'GET', '/api/v1/ppt-generation/list', 'api:ppt-generation:list', 1),
('PPT_GENERATION_DOWNLOAD', '下载PPT', 'GET', '/api/v1/ppt-generation/download/{id}', 'api:ppt-generation:download', 1),
('PPT_GENERATION_PREVIEW', '预览PPT', 'GET', '/api/v1/ppt-generation/preview/{id}', 'api:ppt-generation:preview', 1),
('INTEGRATION_FEISHU_CONFIG', '飞书应用配置详情', 'GET', '/api/v1/integration/feishu/config', 'api:integration-feishu:config', 1),
('INTEGRATION_FEISHU_CONFIG_SAVE', '保存飞书应用配置', 'POST', '/api/v1/integration/feishu/config/save', 'api:integration-feishu:config-save', 1),
('INTEGRATION_FEISHU_TEST_CONNECTION', '测试飞书连接', 'POST', '/api/v1/integration/feishu/test-connection', 'api:integration-feishu:test-connection', 1),
('INTEGRATION_FEISHU_MESSAGE_RECORD_LIST', '飞书消息发送记录', 'GET', '/api/v1/integration/feishu/message-record/list', 'api:integration-feishu:message-record-list', 1),
('INTEGRATION_FEISHU_MESSAGE_RECORD_RESEND', '飞书消息重发', 'POST', '/api/v1/integration/feishu/message-record/resend/{id}', 'api:integration-feishu:message-record-resend', 1),
('INTEGRATION_FEISHU_BOT_CONFIG', '飞书机器人配置', 'GET', '/api/v1/integration/feishu/bot/config', 'api:integration-feishu:bot-config', 1),
('INTEGRATION_FEISHU_BOT_CONFIG_SAVE', '保存飞书机器人配置', 'POST', '/api/v1/integration/feishu/bot/config/save', 'api:integration-feishu:bot-config-save', 1),
('WORKFLOW_START', '发起审批流程', 'POST', '/api/v1/workflow/instance/start', 'api:workflow:start', 1),
('WORKFLOW_TASK_PENDING', '我的待办审批', 'GET', '/api/v1/workflow/task/my-pending', 'api:workflow:pending', 1),
('FEISHU_APPROVAL_DEFINITION_LIST', '飞书审批定义列表', 'GET', '/api/v1/feishu/approval-definition/list', 'api:feishu:approval-definition-list', 1),
('FEISHU_APPROVAL_DEFINITION_CREATE', '创建飞书审批定义', 'POST', '/api/v1/feishu/approval-definition/create', 'api:feishu:approval-definition-create', 1),
('FEISHU_APPROVAL_DEFINITION_UPDATE', '修改飞书审批定义', 'PUT', '/api/v1/feishu/approval-definition/update', 'api:feishu:approval-definition-update', 1),
('FEISHU_APPROVAL_DEFINITION_STATUS', '启停飞书审批定义', 'PUT', '/api/v1/feishu/approval-definition/status/{id}', 'api:feishu:approval-definition-status', 1),
('FEISHU_APPROVAL_DEFINITION_SYNC', '同步飞书审批定义', 'POST', '/api/v1/feishu/approval-definition/sync', 'api:feishu:approval-definition-sync', 1),
('FEISHU_APPROVAL_INSTANCE_CREATE', '发起飞书审批', 'POST', '/api/v1/feishu/approval-instance/create', 'api:feishu:approval-instance-create', 1),
('FEISHU_APPROVAL_INSTANCE_LIST', '飞书审批实例列表', 'GET', '/api/v1/feishu/approval-instance/list', 'api:feishu:approval-instance-list', 1),
('FEISHU_APPROVAL_INSTANCE_DETAIL', '飞书审批实例详情', 'GET', '/api/v1/feishu/approval-instance/{id}', 'api:feishu:approval-instance-detail', 1),
('FEISHU_APPROVAL_INSTANCE_CANCEL', '撤回飞书审批', 'POST', '/api/v1/feishu/approval-instance/cancel/{id}', 'api:feishu:approval-instance-cancel', 1),
('FEISHU_APPROVAL_TASK_LIST', '飞书审批任务列表', 'GET', '/api/v1/feishu/approval-task/list', 'api:feishu:approval-task-list', 1),
('FEISHU_APPROVAL_CALLBACK', '飞书审批回调', 'POST', '/api/v1/feishu/approval/callback', 'api:feishu:approval-callback', 1),
('FEISHU_CALENDAR_CONFIG_LIST', '飞书日历配置列表', 'GET', '/api/v1/feishu/calendar-config/list', 'api:feishu:calendar-config-list', 1),
('FEISHU_CALENDAR_CONFIG_CREATE', '创建飞书日历配置', 'POST', '/api/v1/feishu/calendar-config/create', 'api:feishu:calendar-config-create', 1),
('FEISHU_CALENDAR_CONFIG_UPDATE', '修改飞书日历配置', 'PUT', '/api/v1/feishu/calendar-config/update', 'api:feishu:calendar-config-update', 1),
('FEISHU_CALENDAR_CONFIG_SYNC', '同步飞书日历', 'POST', '/api/v1/feishu/calendar-config/sync', 'api:feishu:calendar-config-sync', 1),
('FEISHU_CALENDAR_EVENT_CREATE', '创建飞书日程', 'POST', '/api/v1/feishu/calendar-event/create', 'api:feishu:calendar-event-create', 1),
('FEISHU_CALENDAR_EVENT_UPDATE', '修改飞书日程', 'PUT', '/api/v1/feishu/calendar-event/update', 'api:feishu:calendar-event-update', 1),
('FEISHU_CALENDAR_EVENT_CANCEL', '取消飞书日程', 'POST', '/api/v1/feishu/calendar-event/cancel/{id}', 'api:feishu:calendar-event-cancel', 1),
('FEISHU_CALENDAR_EVENT_LIST', '飞书日程列表', 'GET', '/api/v1/feishu/calendar-event/list', 'api:feishu:calendar-event-list', 1),
('FEISHU_CALENDAR_EVENT_DETAIL', '飞书日程详情', 'GET', '/api/v1/feishu/calendar-event/{id}', 'api:feishu:calendar-event-detail', 1),
('FEISHU_CALENDAR_CREATE_WEEK_REVIEW', '创建周复盘会议', 'POST', '/api/v1/feishu/calendar-event/create-week-review', 'api:feishu:calendar-create-week-review', 1),
('FEISHU_CALENDAR_CREATE_MONTH_MEETING', '创建月度经营会议', 'POST', '/api/v1/feishu/calendar-event/create-month-meeting', 'api:feishu:calendar-create-month-meeting', 1),
('FEISHU_CALENDAR_CREATE_PROJECT_MEETING', '创建重点项目会议', 'POST', '/api/v1/feishu/calendar-event/create-project-meeting', 'api:feishu:calendar-create-project-meeting', 1),
('FEISHU_CALENDAR_CALLBACK', '飞书日历事件回调', 'POST', '/api/v1/feishu/calendar/callback', 'api:feishu:calendar-callback', 1),
('FEISHU_WIKI_SPACE_LIST', '飞书知识空间列表', 'GET', '/api/v1/feishu/wiki-space/list', 'api:feishu:wiki-space-list', 1),
('FEISHU_WIKI_SPACE_CREATE', '创建飞书知识空间', 'POST', '/api/v1/feishu/wiki-space/create', 'api:feishu:wiki-space-create', 1),
('FEISHU_WIKI_SPACE_UPDATE', '修改飞书知识空间', 'PUT', '/api/v1/feishu/wiki-space/update', 'api:feishu:wiki-space-update', 1),
('FEISHU_WIKI_SPACE_SYNC', '同步飞书知识空间', 'POST', '/api/v1/feishu/wiki-space/sync', 'api:feishu:wiki-space-sync', 1),
('FEISHU_WIKI_NODE_TREE', '飞书知识库节点树', 'GET', '/api/v1/feishu/wiki-node/tree', 'api:feishu:wiki-node-tree', 1),
('FEISHU_WIKI_NODE_CREATE', '创建飞书知识库节点', 'POST', '/api/v1/feishu/wiki-node/create', 'api:feishu:wiki-node-create', 1),
('FEISHU_WIKI_NODE_UPDATE', '修改飞书知识库节点', 'PUT', '/api/v1/feishu/wiki-node/update', 'api:feishu:wiki-node-update', 1),
('FEISHU_WIKI_NODE_SYNC', '同步飞书知识库节点', 'POST', '/api/v1/feishu/wiki-node/sync', 'api:feishu:wiki-node-sync', 1),
('FEISHU_WIKI_DOCUMENT_LIST', '飞书知识文档列表', 'GET', '/api/v1/feishu/wiki-document/list', 'api:feishu:wiki-document-list', 1),
('FEISHU_WIKI_DOCUMENT_CREATE', '创建飞书知识文档', 'POST', '/api/v1/feishu/wiki-document/create', 'api:feishu:wiki-document-create', 1),
('FEISHU_WIKI_DOCUMENT_UPDATE', '修改飞书知识文档', 'PUT', '/api/v1/feishu/wiki-document/update', 'api:feishu:wiki-document-update', 1),
('FEISHU_WIKI_DOCUMENT_PUBLISH', '发布知识文档到飞书', 'POST', '/api/v1/feishu/wiki-document/publish/{id}', 'api:feishu:wiki-document-publish', 1),
('FEISHU_WIKI_DOCUMENT_SYNC', '从飞书同步知识文档', 'POST', '/api/v1/feishu/wiki-document/sync/{id}', 'api:feishu:wiki-document-sync', 1),
('FEISHU_WIKI_DOCUMENT_GENERATE_FROM_SOURCE', '从业务来源生成知识文档', 'POST', '/api/v1/feishu/wiki-document/generate-from-source', 'api:feishu:wiki-document-generate-from-source', 1),
('FEISHU_WIKI_DOCUMENT_VECTORIZE', '知识文档向量化', 'POST', '/api/v1/feishu/wiki-document/vectorize/{id}', 'api:feishu:wiki-document-vectorize', 1),
('FEISHU_WIKI_DOCUMENT_SEARCH', '飞书知识库搜索', 'GET', '/api/v1/feishu/wiki-document/search', 'api:feishu:wiki-document-search', 1),
('FEISHU_WIKI_SYNC_LOG_LIST', '飞书知识库同步日志', 'GET', '/api/v1/feishu/wiki-sync-log/list', 'api:feishu:wiki-sync-log-list', 1),
('DASHBOARD_CHAIRMAN', '董事长驾驶舱', 'GET', '/api/v1/ai-ceo/business-dashboard', 'api:dashboard:chairman', 1)
ON DUPLICATE KEY UPDATE `api_name`=VALUES(`api_name`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化接口权限授权，MVP阶段先保证管理层、销售主任、目标相关页面联调可用。
-- 数据来源：第11部分API接口设计、一期PC Web联调需要；细粒度权限后续由权限后台维护。
-- 更新频率：安装初始化写入；每次新增api_code后按角色权限策略同步增量授权。
INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_CHAIRMAN', 'ROLE_SALES_MANAGEMENT')
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：给一线和中层角色授予登录、自身组织、指标目标只读权限，支撑销售主任/办事处/事业部端MVP联调。
-- 数据来源：一期MVP页面范围；写入依赖sys_role和sys_api_permission自然唯一键。
-- 更新频率：安装初始化写入；后续由权限后台低频调整。
INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_DIVISION_DIRECTOR', 'ROLE_OFFICE_MANAGER', 'ROLE_SALES_DIRECTOR')
  AND (
    a.api_code LIKE 'AUTH_%'
    OR a.api_code LIKE 'ORG_%'
    OR a.api_code LIKE 'INDICATOR_%'
    OR a.api_code LIKE 'TARGET_%'
    OR a.api_code LIKE 'PROCESS_%'
    OR a.api_code LIKE 'EVALUATION_%'
  )
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化指标分类树，支撑指标库、目标管理、看板筛选。
-- 数据来源：第6部分指标库与目标管理中心PRD、动力火车试点指标范围。
-- 更新频率：安装初始化写入；指标体系调整随业务版本低频发布。
INSERT INTO `indicator_category` (`id`, `category_code`, `category_name`, `parent_id`, `sort_no`, `category_status`)
VALUES
(1, 'SALES', '业绩销售', 0, 1, 1),
(2, 'PROJECT_1', '重点项目1', 0, 2, 1),
(3, 'PROJECT_2', '重点项目2', 0, 3, 1),
(4, 'BASE_STABLE', '稳定基本盘', 0, 4, 1)
ON DUPLICATE KEY UPDATE `category_name`=VALUES(`category_name`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化核心指标，支撑目标分解、实际值同步、看板和评分计算。
-- 数据来源：第6部分指标PRD、用户补充说明中BI/分销/ERP/人工/Excel/AI识别实际值来源。
-- 更新频率：安装初始化写入；指标口径变更随版本发布，实际值每30分钟同步。
INSERT INTO `indicator_base` (`id`, `indicator_code`, `indicator_name`, `category_id`, `unit`, `data_source`, `calc_method`, `score_method`, `default_weight`, `is_required`, `is_score_enabled`, `indicator_status`, `sort_no`)
VALUES
(1, 'DYHC', '动力火车', 1, '箱', 'BI', 'SUM', 'RATE', 20, 1, 1, 1, 1),
(2, 'QY', '轻盈', 1, '箱', 'BI', 'SUM', 'RATE', 15, 1, 1, 1, 2),
(3, 'JW', '街舞', 1, '箱', 'BI', 'SUM', 'RATE', 10, 0, 1, 1, 3),
(4, 'HLX', '红楼仙', 1, '箱', 'BI', 'SUM', 'RATE', 10, 0, 1, 1, 4),
(101, 'DEALER_DEV', '经销商开发', 2, '家', 'MANUAL', 'SUM', 'RATE', 10, 1, 1, 1, 1),
(102, 'TERMINAL_KEEP', '终端保有量', 2, '家', 'MANUAL', 'SUM', 'RATE', 10, 1, 1, 1, 2),
(201, 'PACKAGE_BAR_NEW', '新增包量酒吧', 4, '家', 'MANUAL', 'SUM', 'RATE', 10, 1, 1, 1, 1)
ON DUPLICATE KEY UPDATE `indicator_name`=VALUES(`indicator_name`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化目标周期，保证target-service月度目标接口有可查询周期。
-- 数据来源：第6部分目标管理PRD；2026-06为本地开发和演示种子周期。
-- 更新频率：安装初始化写入；正式环境由目标管理模块按月/季度/年度创建。
INSERT INTO `target_period` (`id`, `period_type`, `period_code`, `start_date`, `end_date`, `period_status`)
VALUES
(1, 3, '2026-06', '2026-06-01', '2026-06-30', 1)
ON DUPLICATE KEY UPDATE `start_date`=VALUES(`start_date`), `end_date`=VALUES(`end_date`), `period_status`=VALUES(`period_status`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化销售主任月度目标样例，支撑target-service列表、我的目标和详情接口冒烟测试。
-- 数据来源：第6部分目标管理PRD、本地样例用户SD001和核心指标；实际目标以Excel/预算/人工导入为准。
-- 更新频率：安装初始化写入；正式目标每月制定或审批调整，实际值每30分钟同步后回写。
INSERT INTO `target_monthly` (`id`, `period_id`, `period_code`, `division_id`, `office_id`, `user_id`, `indicator_id`, `target_value`, `actual_value`, `achievement_rate`, `weight`, `data_source`, `target_source`, `audit_status`, `version_no`)
VALUES
(1, 1, '2026-06', 10, 100, 6, 1, 1200.0000, 0.0000, 0.0000, 20.0000, 'BI', 'MANUAL', 2, 1),
(2, 1, '2026-06', 10, 100, 6, 2, 800.0000, 0.0000, 0.0000, 15.0000, 'BI', 'MANUAL', 2, 1),
(3, 1, '2026-06', 10, 100, 6, 101, 5.0000, 0.0000, 0.0000, 10.0000, 'MANUAL', 'MANUAL', 2, 1)
ON DUPLICATE KEY UPDATE `target_value`=VALUES(`target_value`), `weight`=VALUES(`weight`), `audit_status`=VALUES(`audit_status`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化系统参数，支撑填报截止时间、缓存、文件限制和指标实际值同步间隔。
-- 数据来源：技术架构和用户补充说明；指标实际值同步频率固定为每30分钟。
-- 更新频率：安装初始化写入；运维或系统管理员按需低频调整。
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_desc`, `config_status`)
VALUES
('daily.plan.deadline', '14:00', '销售主任提交明日计划截止时间', 1),
('daily.result.deadline', '14:00', '销售主任提交昨日结果截止时间', 1),
('dashboard.cache.minutes', '5', '普通看板缓存时间', 1),
('bigscreen.cache.minutes', '1', '董事长大屏缓存时间', 1),
('file.max.size.mb', '20', '上传文件限制', 1),
('indicator.actual.sync.interval.seconds', '1800', '指标实际值每30分钟同步', 1)
ON DUPLICATE KEY UPDATE `config_value`=VALUES(`config_value`), `config_desc`=VALUES(`config_desc`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化调度任务定义，支撑指标同步、看板快照、排行榜快照和月度归档策略。
-- 数据来源：技术架构设计、数据库分区/归档策略、指标实际值每30分钟同步要求。
-- 更新频率：安装初始化写入；cron表达式由运维低频调整。
INSERT INTO `sys_job` (`job_code`, `job_name`, `cron_expr`, `job_handler`, `job_status`)
VALUES
('INDICATOR_ACTUAL_SYNC_30M', '指标实际值半小时同步', '0 */30 * * * ?', 'indicatorActualSyncJob', 1),
('DASHBOARD_SNAPSHOT_REFRESH', '看板快照刷新', '0 */10 * * * ?', 'dashboardSnapshotRefreshJob', 1),
('RANKING_SNAPSHOT_REFRESH', '排行榜快照刷新', '0 */10 * * * ?', 'rankingSnapshotRefreshJob', 1),
('MONTHLY_ARCHIVE', '月度归档任务', '0 0 2 1 * ?', 'monthlyArchiveJob', 1)
ON DUPLICATE KEY UPDATE `cron_expr`=VALUES(`cron_expr`), `job_handler`=VALUES(`job_handler`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化外部系统注册表，支撑飞书、HR、BI、分销、ERP、财务系统同步配置。
-- 数据来源：飞书集成PRD、技术架构、用户补充说明中的实际值来源。
-- 更新频率：安装初始化写入；连接地址和认证配置由集成管理后台低频维护。
INSERT INTO `integration_external_system_config` (`system_code`, `system_name`, `system_type`, `base_url`, `auth_type`, `timeout_seconds`, `system_status`, `remark`)
VALUES
('FEISHU', '飞书开放平台', 'COLLABORATION', NULL, 'APP_KEY_SECRET', 30, 1, '飞书登录、组织、消息、审批、日历、知识库'),
('HR', '东宝HR', 'HR', NULL, 'TOKEN', 30, 1, '组织和人员源头系统'),
('BI', 'BI系统', 'BI', NULL, 'TOKEN', 30, 1, '指标实际值每30分钟同步'),
('DISTRIBUTION', '分销系统', 'DISTRIBUTION', NULL, 'TOKEN', 30, 1, '指标实际值每30分钟同步'),
('ERP', 'ERP系统', 'ERP', NULL, 'TOKEN', 30, 1, '指标实际值每30分钟同步'),
('FINANCE', '财务系统', 'FINANCE', NULL, 'TOKEN', 30, 1, '董事长/AI总裁财务驾驶舱数据源'),
('AI', 'AI识别服务', 'AI', NULL, 'TOKEN', 30, 1, 'AI识别指标实际值和经营知识沉淀数据源')
ON DUPLICATE KEY UPDATE `system_name`=VALUES(`system_name`), `remark`=VALUES(`remark`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化指标实际值字段映射占位，明确BI/分销/ERP/Excel/AI识别进入indicator_actual_value的字段口径。
-- 数据来源：第11部分指标实际值接口、技术架构、用户补充说明；外部字段名为开发联调占位，正式接入时替换。
-- 更新频率：安装初始化写入；外部系统字段变更时按接口版本低频更新，同步任务每30分钟读取。
INSERT INTO `integration_data_mapping` (`mapping_code`, `system_code`, `biz_type`, `source_field`, `target_field`, `convert_rule`, `mapping_status`)
VALUES
('BI_ACTUAL_DYHC_QTY', 'BI', 'ACTUAL', 'dyhc_qty', 'indicator_actual_value.actual_value', 'indicator_code=DYHC;unit=箱;sync=30m', 1),
('BI_ACTUAL_QY_QTY', 'BI', 'ACTUAL', 'qy_qty', 'indicator_actual_value.actual_value', 'indicator_code=QY;unit=箱;sync=30m', 1),
('DISTRIBUTION_TERMINAL_KEEP', 'DISTRIBUTION', 'ACTUAL', 'terminal_keep_count', 'indicator_actual_value.actual_value', 'indicator_code=TERMINAL_KEEP;unit=家;sync=30m', 1),
('ERP_DEALER_DEV', 'ERP', 'ACTUAL', 'new_dealer_count', 'indicator_actual_value.actual_value', 'indicator_code=DEALER_DEV;unit=家;sync=30m', 1),
('EXCEL_TARGET_MONTHLY', 'EXCEL', 'TARGET', 'monthly_target_value', 'target_monthly.target_value', 'import=manual_review', 1),
('AI_RECOGNIZED_ACTUAL', 'AI', 'ACTUAL', 'recognized_value', 'indicator_actual_value.actual_value', 'source=ocr_or_nlp;need_audit=true', 1)
ON DUPLICATE KEY UPDATE `source_field`=VALUES(`source_field`), `target_field`=VALUES(`target_field`), `convert_rule`=VALUES(`convert_rule`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化AI模型配置，保证AI Agent、Prompt和日志链路能引用稳定model_code。
-- 数据来源：第14部分AI Agent设计、技术架构；MOCK_MODEL用于本地开发，云模型仅存密钥引用不存明文。
-- 更新频率：安装初始化写入；模型供应商和密钥引用由AI配置中心低频维护。
INSERT INTO `ai_model_config` (`model_code`, `model_name`, `provider`, `api_base_url`, `api_key_secret_ref`, `model_version`, `temperature`, `max_tokens`, `model_status`)
VALUES
('MOCK_MODEL', '本地Mock模型', 'MOCK', NULL, NULL, 'mock-v1', 0.20, 4096, 1),
('QWEN_PLUS', '通义千问Plus占位', 'QWEN', NULL, 'secret://ai/qwen-plus', 'qwen-plus', 0.20, 4096, 0),
('DEEPSEEK_CHAT', 'DeepSeek Chat占位', 'DEEPSEEK', NULL, 'secret://ai/deepseek-chat', 'deepseek-chat', 0.20, 4096, 0)
ON DUPLICATE KEY UPDATE `model_name`=VALUES(`model_name`), `provider`=VALUES(`provider`), `model_status`=VALUES(`model_status`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化AI Agent配置，支撑AI分析中心、AI总裁、风险识别和PPT生成的Agent注册。
-- 数据来源：第13部分AI分析中心PRD、第14部分AI Agent设计；一期仅经营分析/问数可作为占位，日报/计划/风险按架构说明二期启用。
-- 更新频率：安装初始化写入；Agent启停和技能绑定由AI配置中心低频维护。
INSERT INTO `ai_agent_config` (`agent_code`, `agent_name`, `agent_type`, `model_code`, `agent_status`, `description`)
VALUES
('PLAN_RESULT_COMPARE_AGENT', '计划结果比对Agent', 'PLAN_COMPARE', 'MOCK_MODEL', 1, '二期启用，用于计划与结果一致性分析'),
('DAILY_REPORT_AGENT', '日报分析Agent', 'DAILY_ANALYSIS', 'MOCK_MODEL', 1, '二期启用，用于日报质量和真实性分析'),
('RISK_WARNING_AGENT', '风险预警Agent', 'RISK_WARNING', 'MOCK_MODEL', 1, '二期启用，用于识别目标、项目、人员风险'),
('BUSINESS_ANALYSIS_AGENT', '经营分析Agent', 'BUSINESS_ANALYSIS', 'MOCK_MODEL', 1, '用于事业部和销售管理部经营分析占位'),
('CHAIRMAN_SECRETARY_AGENT', '董事长秘书Agent', 'CHAIRMAN_SECRETARY', 'MOCK_MODEL', 1, '用于董事长端经营摘要和重点风险问答'),
('DATA_QA_AGENT', 'AI问数Agent', 'BUSINESS_QA', 'MOCK_MODEL', 1, '用于按指标、目标、组织维度问数')
ON DUPLICATE KEY UPDATE `agent_name`=VALUES(`agent_name`), `agent_type`=VALUES(`agent_type`), `model_code`=VALUES(`model_code`), `description`=VALUES(`description`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化AI Skill配置，支撑Agent编排时声明可调用能力。
-- 数据来源：第14部分AI Agent与Skill设计；handler_class为后端后续实现占位。
-- 更新频率：安装初始化写入；Skill启停和配置由AI配置中心低频维护。
INSERT INTO `ai_skill_config` (`skill_code`, `skill_name`, `skill_type`, `description`, `handler_class`, `config_json`, `skill_status`)
VALUES
('SKILL_QUERY_INDICATOR', '指标查询Skill', 'DATA_QUERY', '查询指标库、目标、实际值和看板快照', 'IndicatorQuerySkill', JSON_OBJECT('tables', JSON_ARRAY('indicator_base', 'target_monthly', 'indicator_actual_value')), 1),
('SKILL_RISK_RULE_CHECK', '风险规则识别Skill', 'RULE_CHECK', '根据目标达成率和计划结果偏差识别经营风险', 'RiskRuleCheckSkill', JSON_OBJECT('minAchievementRate', 0.8), 1),
('SKILL_FEISHU_NOTIFY', '飞书通知Skill', 'FEISHU_NOTIFY', '发送飞书消息、审批、日程通知', 'FeishuNotifySkill', JSON_OBJECT('systemCode', 'FEISHU'), 1),
('SKILL_KNOWLEDGE_SEARCH', '知识库检索Skill', 'KNOWLEDGE_SEARCH', '检索飞书知识库和优秀案例', 'KnowledgeSearchSkill', JSON_OBJECT('spaceCodes', JSON_ARRAY('SALES_KNOWLEDGE', 'EXCELLENT_CASE')), 1),
('SKILL_PPT_GENERATE', 'PPT生成Skill', 'FILE_GENERATE', '根据经营报告结构生成PPT任务', 'PptGenerateSkill', JSON_OBJECT('taskTable', 'ppt_generation_task'), 1)
ON DUPLICATE KEY UPDATE `skill_name`=VALUES(`skill_name`), `description`=VALUES(`description`), `config_json`=VALUES(`config_json`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化AI Prompt模板，保证Agent调用时有稳定模板编码和版本。
-- 数据来源：第13/14部分AI PRD；模板内容为本地开发占位，正式上线需业务评审。
-- 更新频率：安装初始化写入；Prompt按版本低频发布，禁止直接覆盖历史版本语义。
INSERT INTO `ai_prompt_template` (`template_code`, `template_name`, `template_type`, `template_content`, `input_schema`, `output_schema`, `version_no`, `template_status`, `remark`)
VALUES
('TPL_BUSINESS_ANALYSIS', '经营分析模板', 'BUSINESS_ANALYSIS', '请基于输入的目标、实际值、组织和风险数据输出经营分析摘要。', JSON_OBJECT('required', JSON_ARRAY('periodCode', 'scopeType')), JSON_OBJECT('fields', JSON_ARRAY('summary', 'risks', 'suggestions')), 1, 1, '本地开发占位模板'),
('TPL_CHAIRMAN_DAILY', '董事长日报模板', 'CHAIRMAN_DAILY', '请面向董事长输出当日经营重点、异常风险和需跟进事项。', JSON_OBJECT('required', JSON_ARRAY('date')), JSON_OBJECT('fields', JSON_ARRAY('highlights', 'warnings', 'todos')), 1, 1, '本地开发占位模板'),
('TPL_DATA_QA', 'AI问数模板', 'BUSINESS_QA', '请根据用户问题选择指标、组织、周期并生成可解释答案。', JSON_OBJECT('required', JSON_ARRAY('question')), JSON_OBJECT('fields', JSON_ARRAY('answer', 'sqlIntent', 'dataScope')), 1, 1, '本地开发占位模板')
ON DUPLICATE KEY UPDATE `template_name`=VALUES(`template_name`), `template_content`=VALUES(`template_content`), `input_schema`=VALUES(`input_schema`), `output_schema`=VALUES(`output_schema`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化通用审批流配置，覆盖目标调整、计划变更、评分申诉、风险关闭等一期/后续审批入口。
-- 数据来源：第11部分审批流接口、飞书PRD审批典型业务、用户建议集成Flowable通用流程引擎。
-- 更新频率：安装初始化写入；审批节点由流程配置后台低频维护，运行实例不可反向修改配置语义。
INSERT INTO `approval_flow_config` (`flow_code`, `flow_name`, `biz_type`, `scope_type`, `scope_id`, `node_config_json`, `flow_status`, `remark`)
VALUES
('FLOW_TARGET_ADJUST', '目标调整审批', 'TARGET_ADJUST', 0, 0, JSON_ARRAY(JSON_OBJECT('nodeNo', 1, 'nodeName', '直属上级审批', 'approverRoleCode', 'ROLE_OFFICE_MANAGER'), JSON_OBJECT('nodeNo', 2, 'nodeName', '销售管理部复核', 'approverRoleCode', 'ROLE_SALES_MANAGEMENT')), 1, '后续由Flowable承载流程实例，当前表保留业务配置'),
('FLOW_PLAN_CHANGE', '计划变更审批', 'PLAN_CHANGE', 0, 0, JSON_ARRAY(JSON_OBJECT('nodeNo', 1, 'nodeName', '办事处经理审批', 'approverRoleCode', 'ROLE_OFFICE_MANAGER')), 1, '销售主任计划变更审批'),
('FLOW_SCORE_APPEAL', '评分申诉审批', 'SCORE_APPEAL', 0, 0, JSON_ARRAY(JSON_OBJECT('nodeNo', 1, 'nodeName', '销售管理部处理', 'approverRoleCode', 'ROLE_SALES_MANAGEMENT')), 1, '评分申诉处理流程'),
('FLOW_WARNING_CLOSE', '风险关闭审批', 'WARNING_HANDLE', 0, 0, JSON_ARRAY(JSON_OBJECT('nodeNo', 1, 'nodeName', '事业部总监确认', 'approverRoleCode', 'ROLE_DIVISION_DIRECTOR')), 1, '风险预警关闭确认流程')
ON DUPLICATE KEY UPDATE `flow_name`=VALUES(`flow_name`), `node_config_json`=VALUES(`node_config_json`), `flow_status`=VALUES(`flow_status`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化飞书审批定义配置，支撑飞书审批同步、发起和回调接口联调。
-- 数据来源：飞书集成PRD V1.0、第11部分V1.2飞书审批补充接口；飞书approval_code为占位，正式同步后回填。
-- 更新频率：安装初始化写入；飞书定义变更时由同步接口人工触发或定时低频同步。
INSERT INTO `feishu_approval_definition` (`definition_code`, `definition_name`, `biz_type`, `feishu_approval_code`, `feishu_approval_name`, `form_schema`, `callback_url`, `definition_status`, `remark`)
VALUES
('FS_TARGET_ADJUST', '飞书目标调整审批', 'TARGET_ADJUST', NULL, NULL, JSON_OBJECT('fields', JSON_ARRAY('periodCode', 'indicatorCode', 'beforeValue', 'afterValue', 'reason')), '/api/v1/feishu/approval/callback', 1, '目标调整审批定义占位'),
('FS_PLAN_CHANGE', '飞书计划变更审批', 'PLAN_CHANGE', NULL, NULL, JSON_OBJECT('fields', JSON_ARRAY('planNo', 'changeReason', 'newPlanContent')), '/api/v1/feishu/approval/callback', 1, '计划变更审批定义占位'),
('FS_SCORE_APPEAL', '飞书评分申诉审批', 'SCORE_APPEAL', NULL, NULL, JSON_OBJECT('fields', JSON_ARRAY('scorePeriod', 'appealReason', 'evidence')), '/api/v1/feishu/approval/callback', 1, '评分申诉审批定义占位')
ON DUPLICATE KEY UPDATE `definition_name`=VALUES(`definition_name`), `form_schema`=VALUES(`form_schema`), `callback_url`=VALUES(`callback_url`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化飞书日历配置，支撑周复盘、月度经营会、项目会议接口联调。
-- 数据来源：飞书集成PRD V1.0、第11部分V1.2飞书日历接口；飞书calendar_id正式同步后回填。
-- 更新频率：安装初始化写入；日历配置由飞书同步或系统管理员低频维护。
INSERT INTO `feishu_calendar_config` (`calendar_code`, `calendar_name`, `feishu_calendar_id`, `owner_user_id`, `calendar_type`, `config_status`, `remark`)
VALUES
('SALES_WEEK_REVIEW', '销售周复盘日历', NULL, 3, 4, 1, '周复盘会议默认日历'),
('SALES_MONTH_MEETING', '月度经营会议日历', NULL, 3, 4, 1, '月度经营会默认日历'),
('PROJECT_MEETING', '重点项目会议日历', NULL, 4, 3, 1, '重点项目推进会议默认日历')
ON DUPLICATE KEY UPDATE `calendar_name`=VALUES(`calendar_name`), `owner_user_id`=VALUES(`owner_user_id`), `config_status`=VALUES(`config_status`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化飞书知识库空间，支撑销售知识、优秀案例、政策制度、会议纪要和AI沉淀知识。
-- 数据来源：飞书集成PRD V1.0、第11部分V1.2知识库接口、第14部分AI知识沉淀场景。
-- 更新频率：安装初始化写入；空间ID和状态由飞书同步接口低频更新。
INSERT INTO `feishu_wiki_space` (`space_code`, `space_name`, `space_type`, `owner_user_id`, `space_status`, `remark`)
VALUES
('SALES_KNOWLEDGE', '销售知识库', 1, 3, 1, '销售话术、政策、案例'),
('EXCELLENT_CASE', '优秀案例库', 2, 3, 1, '优秀日报、周报、项目案例'),
('POLICY_DOC', '政策制度库', 3, 3, 1, '制度、政策、流程'),
('MEETING_MINUTES', '会议纪要库', 4, 3, 1, '经营会议和复盘会议纪要'),
('AI_KNOWLEDGE', 'AI知识库', 5, 3, 1, 'AI自动沉淀的经营分析和问答知识')
ON DUPLICATE KEY UPDATE `space_name`=VALUES(`space_name`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化飞书知识库根节点，支撑知识库树、文档发布和AI知识检索联调。
-- 数据来源：飞书PRD知识库典型业务；节点编码为本系统自然唯一键。
-- 更新频率：安装初始化写入；正式节点由飞书同步或知识库后台低频维护。
INSERT INTO `feishu_wiki_node` (`space_id`, `parent_id`, `node_code`, `node_title`, `node_type`, `source_type`, `source_id`, `node_status`, `sort_no`)
SELECT s.id, 0, CONCAT(s.space_code, '_ROOT'), s.space_name, 1, 'MANUAL', 0, 1, s.id
FROM `feishu_wiki_space` s
WHERE s.space_code IN ('SALES_KNOWLEDGE', 'EXCELLENT_CASE', 'POLICY_DOC', 'MEETING_MINUTES', 'AI_KNOWLEDGE')
ON DUPLICATE KEY UPDATE `node_title`=VALUES(`node_title`), `node_status`=VALUES(`node_status`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：初始化样例知识文档，支撑知识文档列表、搜索、向量化任务接口联调。
-- 数据来源：飞书PRD知识库场景和AI自动沉淀要求；内容为本地开发占位。
-- 更新频率：安装初始化写入；正式文档由人工创建、业务来源生成或飞书同步更新。
INSERT INTO `feishu_wiki_document` (`node_id`, `doc_no`, `doc_title`, `doc_type`, `content_summary`, `content_md`, `tags`, `source_type`, `source_id`, `is_vectorized`, `doc_status`, `publish_time`)
SELECT n.id, 'DOC_SALES_TALK_001', '动力火车铺货话术样例', 1, '用于销售主任拜访和终端铺货沟通。', '## 动力火车铺货话术样例\n\n围绕动销、陈列、促销资源展开沟通。', '销售话术,动力火车', 'MANUAL', 0, 0, 1, CURRENT_TIMESTAMP
FROM `feishu_wiki_node` n
WHERE n.node_code = 'SALES_KNOWLEDGE_ROOT'
ON DUPLICATE KEY UPDATE `doc_title`=VALUES(`doc_title`), `content_summary`=VALUES(`content_summary`), `doc_status`=VALUES(`doc_status`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：创建本机MySQL localhost访问账号，解决宿主机Java服务访问Docker映射端口时的授权差异。
-- 数据来源：本地Docker开发环境；生产环境不得使用此账号密码，应由运维独立创建。
-- 更新频率：安装初始化写入；仅开发环境需要重复执行。
