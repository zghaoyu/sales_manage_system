-- =====================================================
-- XJ-SPM Flyway migration V4
-- Sprint1 points, audit fields, org-scope fields, and permissions
-- =====================================================

SET NAMES utf8mb4;

-- 业务用途：积分明细表，承载评价/评分后产生的积分流水。
-- 数据来源：Sprint1确认决策“包含积分和排行榜最小闭环”。
-- 更新频率：评价、评分、人工调整等业务事件发生时写入；排行榜只按积分汇总生成。
CREATE TABLE IF NOT EXISTS `point_detail` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `point_no` VARCHAR(64) NOT NULL COMMENT '积分流水号',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '积分归属用户ID',
  `employee_no` VARCHAR(64) NOT NULL COMMENT '积分归属员工工号',
  `division_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '事业部ID',
  `office_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '办事处ID',
  `point_period` VARCHAR(32) NOT NULL COMMENT '积分周期编码，如2026-06或2026-W25',
  `point_date` DATE NOT NULL COMMENT '积分发生日期',
  `point_type` VARCHAR(64) NOT NULL COMMENT '积分类型：EVALUATION、SCORE、ADJUST、MANUAL',
  `point_direction` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '积分方向：1=增加，2=扣减',
  `point_value` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '积分值',
  `biz_type` VARCHAR(64) NOT NULL COMMENT '业务类型：WORK_EVALUATION、WORK_SCORE、POINT_ADJUST',
  `biz_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '业务记录ID',
  `source_evaluation_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '来源评价ID',
  `source_score_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '来源评分ID',
  `operator_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '操作人用户ID',
  `reason` VARCHAR(512) DEFAULT NULL COMMENT '积分原因',
  `remark` VARCHAR(512) DEFAULT NULL COMMENT '备注',
  `create_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人用户ID',
  `update_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '最后修改人用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `version` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `is_deleted` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除：0=未删，1=已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_point_no` (`point_no`),
  UNIQUE KEY `uk_biz_point_type` (`biz_type`, `biz_id`, `point_type`),
  KEY `idx_user_period` (`user_id`, `point_period`),
  KEY `idx_employee_period` (`employee_no`, `point_period`),
  KEY `idx_division_period` (`division_id`, `point_period`),
  KEY `idx_office_period` (`office_id`, `point_period`),
  KEY `idx_biz_type_id` (`biz_type`, `biz_id`),
  KEY `idx_source_evaluation_id` (`source_evaluation_id`),
  KEY `idx_source_score_id` (`source_score_id`),
  KEY `idx_point_date` (`point_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='积分明细表';

-- 业务用途：积分汇总表，为个人、团队积分查询和排行榜快照生成提供稳定汇总口径。
-- 数据来源：Sprint1确认决策“排行榜只按积分，不做评分 fallback”。
-- 更新频率：积分明细写入后同步或定时汇总更新。
CREATE TABLE IF NOT EXISTS `point_summary` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `point_period` VARCHAR(32) NOT NULL COMMENT '积分周期编码，如2026-06或2026-W25',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '积分归属用户ID',
  `employee_no` VARCHAR(64) NOT NULL COMMENT '积分归属员工工号',
  `division_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '事业部ID',
  `office_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '办事处ID',
  `earned_points` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '累计获得积分',
  `deducted_points` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '累计扣减积分',
  `total_points` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '当前总积分',
  `detail_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '积分明细数量',
  `rank_no` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '周期内排名',
  `last_point_time` DATETIME DEFAULT NULL COMMENT '最近积分变动时间',
  `summary_status` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '汇总状态：0=无效，1=有效',
  `create_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人用户ID',
  `update_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '最后修改人用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `version` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `is_deleted` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除：0=未删，1=已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_period_user` (`point_period`, `user_id`),
  KEY `idx_employee_period` (`employee_no`, `point_period`),
  KEY `idx_division_period` (`division_id`, `point_period`),
  KEY `idx_office_period` (`office_id`, `point_period`),
  KEY `idx_total_points` (`total_points`),
  KEY `idx_rank_no` (`rank_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='积分汇总表';

-- 业务用途：记录工作结果审核意见，支撑结果审核真实落库和驳回原因追踪。
ALTER TABLE `work_result`
  ADD COLUMN `audit_remark` VARCHAR(512) DEFAULT NULL COMMENT '审核备注/驳回原因' AFTER `audit_time`;

-- 业务用途：补齐评价表组织维度字段，支撑OFFICE/DIVISION数据权限和团队评价查询。
ALTER TABLE `work_evaluation`
  ADD COLUMN `division_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '事业部ID' AFTER `evaluator_user_id`,
  ADD COLUMN `office_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '办事处ID' AFTER `division_id`,
  ADD KEY `idx_division_evaluation_date` (`division_id`, `evaluation_date`),
  ADD KEY `idx_office_evaluation_date` (`office_id`, `evaluation_date`);

-- 业务用途：补齐评分表组织维度字段，支撑OFFICE/DIVISION数据权限和积分/排行汇总。
ALTER TABLE `work_score`
  ADD COLUMN `division_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '事业部ID' AFTER `evaluator_user_id`,
  ADD COLUMN `office_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '办事处ID' AFTER `division_id`,
  ADD KEY `idx_division_period` (`division_id`, `score_period`, `period_code`),
  ADD KEY `idx_office_period` (`office_id`, `score_period`, `period_code`);

-- 业务用途：明确排行榜快照排名值来源为积分，避免按评分fallback。
ALTER TABLE `ranking_snapshot`
  MODIFY COLUMN `score_value` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '积分排名值';

-- 业务用途：新增积分菜单入口，支撑PC/H5后续按角色展示积分和排行榜。
INSERT INTO `sys_menu` (`parent_id`, `menu_code`, `menu_name`, `menu_type`, `path`, `component`, `icon`, `permission_code`, `sort_no`, `visible`, `menu_status`)
VALUES
(0, 'POINT', '积分中心', 1, '/point', 'Layout', 'Medal', 'menu:point', 55, 1, 1)
ON DUPLICATE KEY UPDATE `menu_name`=VALUES(`menu_name`), `path`=VALUES(`path`), `permission_code`=VALUES(`permission_code`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：给基础角色授予积分菜单，角色编码沿用ROLE_SALES_MANAGEMENT。
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM `sys_role` r
JOIN `sys_menu` m ON m.menu_code = 'POINT'
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_CHAIRMAN', 'ROLE_SALES_MANAGEMENT', 'ROLE_DIVISION_DIRECTOR', 'ROLE_OFFICE_MANAGER', 'ROLE_SALES_DIRECTOR')
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：补齐Sprint1主链路、积分、排行榜查询接口权限种子。
INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('PROCESS_WORK_PLAN_DETAIL', '查询工作计划详情', 'GET', '/api/v1/work-plan/detail/{id}', 'api:process:work-plan-detail', 1),
('PROCESS_WORK_PLAN_SAVE', '保存工作计划', 'POST', '/api/v1/work-plan/save', 'api:process:work-plan-save', 1),
('PROCESS_WORK_PLAN_DELETE', '删除工作计划', 'DELETE', '/api/v1/work-plan/delete/{id}', 'api:process:work-plan-delete', 1),
('PROCESS_WORK_PLAN_PENDING_APPROVE', '查询待审核工作计划', 'GET', '/api/v1/work-plan/pending-approve', 'api:process:work-plan-pending-approve', 1),
('PROCESS_WORK_PLAN_APPROVE', '审核工作计划', 'POST', '/api/v1/work-plan/approve', 'api:process:work-plan-approve', 1),
('PROCESS_WORK_RESULT_DETAIL', '查询工作结果详情', 'GET', '/api/v1/work-result/detail/{id}', 'api:process:work-result-detail', 1),
('PROCESS_WORK_RESULT_SAVE', '保存工作结果', 'POST', '/api/v1/work-result/save', 'api:process:work-result-save', 1),
('PROCESS_WORK_RESULT_DELETE', '删除工作结果', 'DELETE', '/api/v1/work-result/delete/{id}', 'api:process:work-result-delete', 1),
('PROCESS_WORK_RESULT_PENDING_AUDIT', '查询待审核工作结果', 'GET', '/api/v1/work-result/pending-audit', 'api:process:work-result-pending-audit', 1),
('PROCESS_WORK_RESULT_AUDIT', '审核工作结果', 'POST', '/api/v1/work-result/audit', 'api:process:work-result-audit', 1),
('EVALUATION_CREATE', '创建工作评价', 'POST', '/api/v1/evaluation/create', 'api:evaluation:create', 1),
('EVALUATION_SCORE_SUBMIT', '提交评分', 'POST', '/api/v1/score/submit', 'api:evaluation:score-submit', 1),
('EVALUATION_SCORE_RULE_LIST', '评分规则列表', 'GET', '/api/v1/score-rule/list', 'api:evaluation:score-rule-list', 1),
('POINTS_QUERY', '查询积分', 'GET', '/api/v1/points/**', 'api:points:query', 1),
('POINTS_WRITE', '写入积分', 'POST', '/api/v1/points/**', 'api:points:write', 1),
('POINTS_MY_SUMMARY', '我的积分汇总', 'GET', '/api/v1/points/my-summary', 'api:points:query', 1),
('POINTS_MY_DETAIL', '我的积分明细', 'GET', '/api/v1/points/my-detail', 'api:points:query', 1),
('RANKING_QUERY', '查询排行榜', 'GET', '/api/v1/ranking/**', 'api:ranking:query', 1),
('RANKING_SNAPSHOT_LIST', '查询排行榜快照', 'GET', '/api/v1/ranking/snapshot/list', 'api:ranking:snapshot-list', 1),
('OFFICE_MANAGER_TEAM_RANKING', '办事处团队排行榜', 'GET', '/api/v1/office-manager/team-ranking', 'api:office-manager:team-ranking', 1)
ON DUPLICATE KEY UPDATE `api_name`=VALUES(`api_name`), `http_method`=VALUES(`http_method`), `api_path`=VALUES(`api_path`), `permission_code`=VALUES(`permission_code`), `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：管理层和董事长可读取/刷新积分排行榜相关能力，销售管理部仍使用ROLE_SALES_MANAGEMENT。
INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_CHAIRMAN', 'ROLE_SALES_MANAGEMENT')
  AND a.api_code IN (
    'PROCESS_WORK_PLAN_DETAIL',
    'PROCESS_WORK_PLAN_SAVE',
    'PROCESS_WORK_PLAN_DELETE',
    'PROCESS_WORK_PLAN_PENDING_APPROVE',
    'PROCESS_WORK_PLAN_APPROVE',
    'PROCESS_WORK_RESULT_DETAIL',
    'PROCESS_WORK_RESULT_SAVE',
    'PROCESS_WORK_RESULT_DELETE',
    'PROCESS_WORK_RESULT_PENDING_AUDIT',
    'PROCESS_WORK_RESULT_AUDIT',
    'EVALUATION_CREATE',
    'EVALUATION_SCORE_SUBMIT',
    'EVALUATION_SCORE_RULE_LIST',
    'POINTS_QUERY',
    'POINTS_WRITE',
    'POINTS_MY_SUMMARY',
    'POINTS_MY_DETAIL',
    'RANKING_QUERY',
    'RANKING_SNAPSHOT_LIST',
    'OFFICE_MANAGER_TEAM_RANKING',
    'RANKING_SNAPSHOT_REFRESH'
  )
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;

-- 业务用途：一线和中层角色按主链路最小闭环授予写入/审核/查看权限。
INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE (
    r.role_code = 'ROLE_SALES_DIRECTOR'
    AND a.api_code IN (
      'PROCESS_WORK_PLAN_DETAIL',
      'PROCESS_WORK_PLAN_SAVE',
      'PROCESS_WORK_PLAN_DELETE',
      'PROCESS_WORK_RESULT_DETAIL',
      'PROCESS_WORK_RESULT_SAVE',
      'PROCESS_WORK_RESULT_DELETE',
      'EVALUATION_MY_LIST',
      'EVALUATION_SCORE_MY',
      'EVALUATION_SCORE_RULE_LIST',
      'POINTS_QUERY',
      'POINTS_MY_SUMMARY',
      'POINTS_MY_DETAIL',
      'RANKING_QUERY',
      'RANKING_SNAPSHOT_LIST'
    )
  )
  OR (
    r.role_code = 'ROLE_OFFICE_MANAGER'
    AND a.api_code IN (
      'PROCESS_WORK_PLAN_DETAIL',
      'PROCESS_WORK_PLAN_PENDING_APPROVE',
      'PROCESS_WORK_PLAN_APPROVE',
      'PROCESS_WORK_RESULT_DETAIL',
      'PROCESS_WORK_RESULT_PENDING_AUDIT',
      'PROCESS_WORK_RESULT_AUDIT',
      'EVALUATION_CREATE',
      'EVALUATION_SCORE_SUBMIT',
      'EVALUATION_SCORE_RULE_LIST',
      'POINTS_QUERY',
      'POINTS_MY_SUMMARY',
      'POINTS_MY_DETAIL',
      'RANKING_QUERY',
      'RANKING_SNAPSHOT_LIST',
      'OFFICE_MANAGER_TEAM_RANKING'
    )
  )
  OR (
    r.role_code = 'ROLE_DIVISION_DIRECTOR'
    AND a.api_code IN (
      'EVALUATION_SCORE_RULE_LIST',
      'POINTS_QUERY',
      'POINTS_MY_SUMMARY',
      'POINTS_MY_DETAIL',
      'RANKING_QUERY',
      'RANKING_SNAPSHOT_LIST',
      'OFFICE_MANAGER_TEAM_RANKING'
    )
  )
ON DUPLICATE KEY UPDATE `update_time`=CURRENT_TIMESTAMP;
