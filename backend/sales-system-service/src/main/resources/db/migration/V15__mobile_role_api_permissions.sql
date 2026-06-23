-- Mobile UAT role API permissions.
-- WHY: Mobile pages use real APIs and must rely on role API grants instead of frontend-only menus.

INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('DASHBOARD_SALES_DIRECTOR', '销售主任移动端首页', 'GET', '/api/v1/sales-director/dashboard', 'api:dashboard:sales-director', 1),
('DASHBOARD_OFFICE_MANAGER', '办事处经理移动端首页', 'GET', '/api/v1/office-manager/dashboard', 'api:dashboard:office-manager', 1),
('DASHBOARD_OFFICE_MANAGER_TEAM_MEMBERS', '办事处团队成员', 'GET', '/api/v1/office-manager/team-members', 'api:dashboard:office-manager-team-members', 1),
('DASHBOARD_OFFICE_MANAGER_MEMBER_PROFILE', '办事处成员画像', 'GET', '/api/v1/office-manager/member-profile/{id}', 'api:dashboard:office-manager-member-profile', 1),
('DASHBOARD_OFFICE_MANAGER_TARGET_SUMMARY', '办事处目标概览', 'GET', '/api/v1/office-manager/target-summary', 'api:dashboard:office-manager-target-summary', 1),
('DASHBOARD_OFFICE_MANAGER_PROJECT_SUMMARY', '办事处重点项目概览', 'GET', '/api/v1/office-manager/project-summary', 'api:dashboard:office-manager-project-summary', 1),
('DASHBOARD_OFFICE_MANAGER_RISK_MEMBERS', '办事处风险成员', 'GET', '/api/v1/office-manager/risk-members', 'api:dashboard:office-manager-risk-members', 1),
('DIVISION_DIRECTOR_H5_DASHBOARD', '事业部总监总览', 'GET', '/api/v1/division-director/h5-dashboard', 'api:division-director:h5-dashboard', 1),
('DIVISION_DIRECTOR_OFFICE_RANKING', '事业部办事处排行', 'GET', '/api/v1/division-director/office-ranking', 'api:division-director:office-ranking', 1),
('PROCESS_WORK_PLAN_MY_LIST', '查询我的工作计划', 'GET', '/api/v1/work-plan/my-list', 'api:process:work-plan-my-list', 1),
('PROCESS_WORK_RESULT_MY_LIST', '查询我的工作结果', 'GET', '/api/v1/work-result/my-list', 'api:process:work-result-my-list', 1),
('PROCESS_DAILY_REPORT_MY_LIST', '查询我的日报', 'GET', '/api/v1/daily-report/my-list', 'api:process:daily-report-my-list', 1),
('PROCESS_DAILY_REPORT_SAVE', '保存日报', 'POST', '/api/v1/daily-report/save', 'api:process:daily-report-save', 1),
('EVALUATION_MY_LIST', '查询我的评价', 'GET', '/api/v1/evaluation/my-list', 'api:evaluation:my-list', 1),
('EVALUATION_SCORE_MY', '查询我的评分', 'GET', '/api/v1/score/my', 'api:evaluation:score-my', 1)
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
WHERE r.role_code = 'ROLE_SALES_DIRECTOR'
  AND a.api_code IN (
    'DASHBOARD_SALES_DIRECTOR',
    'TARGET_MONTHLY_MY',
    'TARGET_MONTHLY_LIST_COMPAT',
    'PROCESS_WORK_PLAN_MY_LIST',
    'PROCESS_WORK_PLAN_DETAIL',
    'PROCESS_WORK_PLAN_SAVE',
    'PROCESS_WORK_RESULT_MY_LIST',
    'PROCESS_WORK_RESULT_DETAIL',
    'PROCESS_WORK_RESULT_SAVE',
    'PROCESS_DAILY_REPORT_MY_LIST',
    'PROCESS_WEEKLY_REPORT_MY_LIST',
    'EVALUATION_MY_LIST',
    'EVALUATION_SCORE_MY',
    'EVALUATION_SCORE_RULE_LIST',
    'POINTS_QUERY',
    'POINTS_MY_SUMMARY',
    'POINTS_MY_DETAIL',
    'RANKING_QUERY',
    'RANKING_SNAPSHOT_LIST',
    'ORG_CURRENT_USER',
    'ORG_USER_DETAIL'
  )
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code = 'ROLE_OFFICE_MANAGER'
  AND a.api_code IN (
    'DASHBOARD_OFFICE_MANAGER',
    'DASHBOARD_OFFICE_MANAGER_TEAM_MEMBERS',
    'DASHBOARD_OFFICE_MANAGER_MEMBER_PROFILE',
    'DASHBOARD_OFFICE_MANAGER_TARGET_SUMMARY',
    'DASHBOARD_OFFICE_MANAGER_PROJECT_SUMMARY',
    'DASHBOARD_OFFICE_MANAGER_RISK_MEMBERS',
    'TARGET_MONTHLY_MY',
    'TARGET_MONTHLY_LIST_COMPAT',
    'PROCESS_WORK_PLAN_MY_LIST',
    'PROCESS_WORK_PLAN_DETAIL',
    'PROCESS_WORK_PLAN_PENDING_APPROVE',
    'PROCESS_WORK_PLAN_APPROVE',
    'PROCESS_WORK_RESULT_MY_LIST',
    'PROCESS_WORK_RESULT_DETAIL',
    'PROCESS_WORK_RESULT_PENDING_AUDIT',
    'PROCESS_WORK_RESULT_AUDIT',
    'PROCESS_DAILY_REPORT_MY_LIST',
    'PROCESS_WEEKLY_REPORT_MY_LIST',
    'EVALUATION_MY_LIST',
    'EVALUATION_CREATE',
    'EVALUATION_SCORE_MY',
    'EVALUATION_SCORE_RULE_LIST',
    'EVALUATION_SCORE_SUBMIT',
    'POINTS_QUERY',
    'POINTS_MY_SUMMARY',
    'POINTS_MY_DETAIL',
    'RANKING_QUERY',
    'RANKING_SNAPSHOT_LIST',
    'OFFICE_MANAGER_TEAM_RANKING',
    'ORG_CURRENT_USER',
    'ORG_USER_DETAIL',
    'ORG_USER_LIST'
  )
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code = 'ROLE_DIVISION_DIRECTOR'
  AND a.api_code IN (
    'DIVISION_DIRECTOR_H5_DASHBOARD',
    'DIVISION_DIRECTOR_OFFICE_RANKING',
    'TARGET_MONTHLY_MY',
    'TARGET_MONTHLY_LIST_COMPAT',
    'PROCESS_WORK_PLAN_MY_LIST',
    'PROCESS_WORK_PLAN_DETAIL',
    'PROCESS_WORK_RESULT_MY_LIST',
    'PROCESS_WORK_RESULT_DETAIL',
    'PROCESS_DAILY_REPORT_MY_LIST',
    'PROCESS_WEEKLY_REPORT_MY_LIST',
    'EVALUATION_MY_LIST',
    'EVALUATION_SCORE_MY',
    'POINTS_QUERY',
    'POINTS_MY_SUMMARY',
    'POINTS_MY_DETAIL',
    'RANKING_QUERY',
    'RANKING_SNAPSHOT_LIST',
    'OFFICE_MANAGER_TEAM_RANKING',
    'ORG_CURRENT_USER',
    'ORG_USER_DETAIL',
    'ORG_USER_LIST'
  )
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;
