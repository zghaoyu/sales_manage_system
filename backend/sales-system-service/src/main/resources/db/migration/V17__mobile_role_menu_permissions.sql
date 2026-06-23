-- 移动端角色功能菜单授权。
-- WHY: sales-mobile 按权限模型展示功能模块，后台系统也需要能按角色查看和配置这些移动端菜单。

INSERT INTO `sys_menu` (
    `parent_id`,
    `menu_code`,
    `menu_name`,
    `menu_type`,
    `path`,
    `component`,
    `icon`,
    `permission_code`,
    `sort_no`,
    `visible`,
    `menu_status`
)
VALUES
(0, 'MOBILE_SALES_DIRECTOR', '移动端-销售主任', 1, '/mobile/sales-director', 'MobileLayout', 'User', 'menu:mobile:sales-director', 901, 1, 1),
(0, 'MOBILE_OFFICE_MANAGER', '移动端-办事处经理', 1, '/mobile/office-manager', 'MobileLayout', 'Team', 'menu:mobile:office-manager', 902, 1, 1),
(0, 'MOBILE_DIVISION_DIRECTOR', '移动端-事业部总监', 1, '/mobile/division-director', 'MobileLayout', 'DataAnalysis', 'menu:mobile:division-director', 903, 1, 1)
ON DUPLICATE KEY UPDATE
  `menu_name` = VALUES(`menu_name`),
  `path` = VALUES(`path`),
  `component` = VALUES(`component`),
  `icon` = VALUES(`icon`),
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = VALUES(`visible`),
  `menu_status` = VALUES(`menu_status`),
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_menu` (
    `parent_id`,
    `menu_code`,
    `menu_name`,
    `menu_type`,
    `path`,
    `component`,
    `icon`,
    `permission_code`,
    `sort_no`,
    `visible`,
    `menu_status`
)
SELECT parent.id, child.menu_code, child.menu_name, 2, child.path, child.component, child.icon, child.permission_code, child.sort_no, 1, 1
FROM `sys_menu` parent
JOIN (
    SELECT 'MOBILE_SALES_DIRECTOR' parent_code, 'MOBILE_SD_HOME' menu_code, '首页' menu_name, '/pages/sales-director/workbench/index' path, 'sales-mobile/sales-director/workbench' component, 'HomeFilled' icon, 'menu:mobile:sd:home' permission_code, 10 sort_no
    UNION ALL SELECT 'MOBILE_SALES_DIRECTOR', 'MOBILE_SD_TARGET_MY', '我的目标', '/pages/sales-director/targets/index', 'sales-mobile/sales-director/targets', 'Aim', 'menu:mobile:sd:target-my', 20
    UNION ALL SELECT 'MOBILE_SALES_DIRECTOR', 'MOBILE_SD_WORK_PLAN', '工作计划', '/pages/sales-director/plans/index', 'sales-mobile/sales-director/plans', 'List', 'menu:mobile:sd:work-plan', 30
    UNION ALL SELECT 'MOBILE_SALES_DIRECTOR', 'MOBILE_SD_WORK_RESULT', '工作结果', '/pages/sales-director/results/index', 'sales-mobile/sales-director/results', 'Document', 'menu:mobile:sd:work-result', 40
    UNION ALL SELECT 'MOBILE_SALES_DIRECTOR', 'MOBILE_SD_DAILY_REPORT', '日报', '/pages/sales-director/report/index', 'sales-mobile/sales-director/report', 'Calendar', 'menu:mobile:sd:daily-report', 50
    UNION ALL SELECT 'MOBILE_SALES_DIRECTOR', 'MOBILE_SD_WEEKLY_REPORT', '周报', '/pages/sales-director/weekly/index', 'sales-mobile/sales-director/weekly', 'Calendar', 'menu:mobile:sd:weekly-report', 60
    UNION ALL SELECT 'MOBILE_SALES_DIRECTOR', 'MOBILE_SD_EVALUATION_MY', '我的评价', '/pages/sales-director/evaluation/index', 'sales-mobile/sales-director/evaluation', 'Star', 'menu:mobile:sd:evaluation-my', 70
    UNION ALL SELECT 'MOBILE_SALES_DIRECTOR', 'MOBILE_SD_SCORE_MY', '我的评分', '/pages/sales-director/score/index', 'sales-mobile/sales-director/score', 'Medal', 'menu:mobile:sd:score-my', 80
    UNION ALL SELECT 'MOBILE_SALES_DIRECTOR', 'MOBILE_SD_PROFILE', '我的', '/pages/sales-director/profile/index', 'sales-mobile/sales-director/profile', 'User', 'menu:mobile:sd:profile', 90

    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_HOME', '团队首页', '/pages/office-manager/workbench/index', 'sales-mobile/office-manager/workbench', 'HomeFilled', 'menu:mobile:om:home', 10
    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_TEAM_MEMBERS', '团队成员', '/pages/office-manager/team/index', 'sales-mobile/office-manager/team', 'Team', 'menu:mobile:om:team-members', 20
    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_MEMBER_PROFILE', '销售主任详情', '/pages/office-manager/member-profile/index', 'sales-mobile/office-manager/member-profile', 'User', 'menu:mobile:om:member-profile', 30
    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_TEAM_TARGET', '团队目标', '/pages/office-manager/targets/index', 'sales-mobile/office-manager/targets', 'Aim', 'menu:mobile:om:team-target', 40
    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_OFFICE_TARGET', '办事处目标', '/pages/office-manager/targets/index', 'sales-mobile/office-manager/targets', 'Aim', 'menu:mobile:om:office-target', 50
    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_TARGET_ANALYSIS', '目标完成分析', '/pages/office-manager/targets/index', 'sales-mobile/office-manager/targets', 'DataAnalysis', 'menu:mobile:om:target-analysis', 60
    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_PLAN_APPROVAL', '计划审核', '/pages/office-manager/approvals/index', 'sales-mobile/office-manager/approvals', 'Operation', 'menu:mobile:om:plan-approval', 70
    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_RESULT_APPROVAL', '结果审核', '/pages/office-manager/approvals/index', 'sales-mobile/office-manager/approvals', 'Operation', 'menu:mobile:om:result-approval', 80
    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_DAILY_EVALUATION', '每日评价', '/pages/office-manager/evaluation/index', 'sales-mobile/office-manager/evaluation', 'Star', 'menu:mobile:om:daily-evaluation', 90
    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_WEEKLY_SCORE', '周评分', '/pages/office-manager/score/index', 'sales-mobile/office-manager/score', 'Medal', 'menu:mobile:om:weekly-score', 100
    UNION ALL SELECT 'MOBILE_OFFICE_MANAGER', 'MOBILE_OM_RANKING', '排行榜', '/pages/office-manager/ranking/index', 'sales-mobile/office-manager/ranking', 'DataLine', 'menu:mobile:om:ranking', 110

    UNION ALL SELECT 'MOBILE_DIVISION_DIRECTOR', 'MOBILE_DD_HOME', '首页', '/pages/division-director/h5/index', 'sales-mobile/division-director/h5', 'HomeFilled', 'menu:mobile:dd:home', 10
    UNION ALL SELECT 'MOBILE_DIVISION_DIRECTOR', 'MOBILE_DD_DIVISION_TARGET', '事业部目标', '/pages/division-director/module/index?module=divisionTarget', 'sales-mobile/division-director/module', 'Aim', 'menu:mobile:dd:division-target', 20
    UNION ALL SELECT 'MOBILE_DIVISION_DIRECTOR', 'MOBILE_DD_OFFICE_MANAGEMENT', '办事处管理', '/pages/division-director/module/index?module=officeManagement', 'sales-mobile/division-director/module', 'OfficeBuilding', 'menu:mobile:dd:office-management', 30
    UNION ALL SELECT 'MOBILE_DIVISION_DIRECTOR', 'MOBILE_DD_MANAGER_MANAGEMENT', '办事处经理管理', '/pages/division-director/module/index?module=managerManagement', 'sales-mobile/division-director/module', 'UserFilled', 'menu:mobile:dd:manager-management', 40
    UNION ALL SELECT 'MOBILE_DIVISION_DIRECTOR', 'MOBILE_DD_SALES_DIRECTOR_MANAGEMENT', '销售主任管理', '/pages/division-director/module/index?module=salesDirectorManagement', 'sales-mobile/division-director/module', 'User', 'menu:mobile:dd:sales-director-management', 50
    UNION ALL SELECT 'MOBILE_DIVISION_DIRECTOR', 'MOBILE_DD_PROJECT_MANAGEMENT', '重点项目管理', '/pages/division-director/module/index?module=projectManagement', 'sales-mobile/division-director/module', 'Flag', 'menu:mobile:dd:project-management', 60
    UNION ALL SELECT 'MOBILE_DIVISION_DIRECTOR', 'MOBILE_DD_TARGET_MANAGEMENT', '目标管理', '/pages/division-director/module/index?module=targetManagement', 'sales-mobile/division-director/module', 'Aim', 'menu:mobile:dd:target-management', 70
    UNION ALL SELECT 'MOBILE_DIVISION_DIRECTOR', 'MOBILE_DD_APPROVAL_CENTER', '审批中心', '/pages/division-director/module/index?module=approvalCenter', 'sales-mobile/division-director/module', 'Operation', 'menu:mobile:dd:approval-center', 80
    UNION ALL SELECT 'MOBILE_DIVISION_DIRECTOR', 'MOBILE_DD_BUSINESS_ANALYSIS', '经营分析', '/pages/division-director/module/index?module=businessAnalysis', 'sales-mobile/division-director/module', 'DataAnalysis', 'menu:mobile:dd:business-analysis', 90
) child ON child.parent_code = parent.menu_code
WHERE parent.is_deleted = 0
ON DUPLICATE KEY UPDATE
  `parent_id` = VALUES(`parent_id`),
  `menu_name` = VALUES(`menu_name`),
  `path` = VALUES(`path`),
  `component` = VALUES(`component`),
  `icon` = VALUES(`icon`),
  `permission_code` = VALUES(`permission_code`),
  `sort_no` = VALUES(`sort_no`),
  `visible` = VALUES(`visible`),
  `menu_status` = VALUES(`menu_status`),
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM `sys_role` r
JOIN `sys_menu` m ON m.is_deleted = 0
WHERE (
    r.role_code = 'ROLE_SALES_DIRECTOR'
    AND m.menu_code IN (
      'MOBILE_SALES_DIRECTOR',
      'MOBILE_SD_HOME',
      'MOBILE_SD_TARGET_MY',
      'MOBILE_SD_WORK_PLAN',
      'MOBILE_SD_WORK_RESULT',
      'MOBILE_SD_DAILY_REPORT',
      'MOBILE_SD_WEEKLY_REPORT',
      'MOBILE_SD_EVALUATION_MY',
      'MOBILE_SD_SCORE_MY',
      'MOBILE_SD_PROFILE'
    )
  )
  OR (
    r.role_code = 'ROLE_OFFICE_MANAGER'
    AND m.menu_code IN (
      'MOBILE_OFFICE_MANAGER',
      'MOBILE_OM_HOME',
      'MOBILE_OM_TEAM_MEMBERS',
      'MOBILE_OM_MEMBER_PROFILE',
      'MOBILE_OM_TEAM_TARGET',
      'MOBILE_OM_OFFICE_TARGET',
      'MOBILE_OM_TARGET_ANALYSIS',
      'MOBILE_OM_PLAN_APPROVAL',
      'MOBILE_OM_RESULT_APPROVAL',
      'MOBILE_OM_DAILY_EVALUATION',
      'MOBILE_OM_WEEKLY_SCORE',
      'MOBILE_OM_RANKING'
    )
  )
  OR (
    r.role_code = 'ROLE_DIVISION_DIRECTOR'
    AND m.menu_code IN (
      'MOBILE_DIVISION_DIRECTOR',
      'MOBILE_DD_HOME',
      'MOBILE_DD_DIVISION_TARGET',
      'MOBILE_DD_OFFICE_MANAGEMENT',
      'MOBILE_DD_MANAGER_MANAGEMENT',
      'MOBILE_DD_SALES_DIRECTOR_MANAGEMENT',
      'MOBILE_DD_PROJECT_MANAGEMENT',
      'MOBILE_DD_TARGET_MANAGEMENT',
      'MOBILE_DD_APPROVAL_CENTER',
      'MOBILE_DD_BUSINESS_ANALYSIS'
    )
  )
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `update_time` = CURRENT_TIMESTAMP;
