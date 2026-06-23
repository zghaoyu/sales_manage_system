-- Org permission sync fixes, lazy department API permission, user role assignment, and UAT test hierarchy.

INSERT INTO `sys_api_permission` (`api_code`, `api_name`, `http_method`, `api_path`, `permission_code`, `api_status`)
VALUES
('ORG_DEPT_CHILDREN', '懒加载下级部门', 'GET', '/api/v1/org/depts/children', 'api:org:dept-children', 1),
('SYSTEM_ASSIGN_USER_ROLES', '配置人员角色', 'POST', '/api/v1/role/assign-user-roles', 'api:system:assign-user-roles', 1)
ON DUPLICATE KEY UPDATE
  `api_name`=VALUES(`api_name`),
  `http_method`=VALUES(`http_method`),
  `api_path`=VALUES(`api_path`),
  `permission_code`=VALUES(`permission_code`),
  `api_status`=VALUES(`api_status`),
  `update_time`=CURRENT_TIMESTAMP,
  `is_deleted`=0;

INSERT INTO `sys_role_api` (`role_id`, `api_id`)
SELECT r.id, a.id
FROM `sys_role` r
JOIN `sys_api_permission` a
WHERE r.role_code IN ('ROLE_ADMIN', 'ROLE_SALES_MANAGEMENT', 'ROLE_MARKETING_MANAGER')
  AND a.api_code IN ('ORG_DEPT_CHILDREN', 'SYSTEM_ASSIGN_USER_ROLES')
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

-- Remove old demo departments requested by UAT. Users are not deleted; new test accounts below should be used.
UPDATE `sys_dept`
SET `is_deleted`=1, `dept_status`=0, `update_time`=CURRENT_TIMESTAMP
WHERE `dept_code` IN ('DIV_NIGHT_01', 'DIV_NIGHT_02', 'OFFICE_FOSHAN', 'OFFICE_GUANGZHOU');

-- Reclassify Feishu top sales/marketing departments after full contact sync.
UPDATE `sys_dept`
SET `dept_type` = CASE
    WHEN `dept_name` IN ('饮料事业一部', '饮料事业二部', '夜经济事业一部', '夜经济事业二部') THEN 2
    WHEN `dept_name` LIKE '%办事处%' THEN 3
    WHEN `parent_id` = 0 THEN 1
    ELSE 4
  END,
  `update_time`=CURRENT_TIMESTAMP
WHERE `is_deleted`=0
  AND (
    `dept_name` IN ('饮料事业一部', '饮料事业二部', '夜经济事业一部', '夜经济事业二部', '营销管理部', '数字化建设部')
    OR `dept_name` LIKE '%办事处%'
  );

-- Test hierarchy.
INSERT INTO `sys_dept` (`dept_code`, `dept_name`, `parent_id`, `dept_type`, `sort_no`, `dept_status`, `is_deleted`)
VALUES
('TEST_DIV_A', '测试事业部A', 0, 2, 9100, 1, 0),
('TEST_OFFICE_A', '测试办事处A', 0, 3, 9110, 1, 0),
('TEST_OFFICE_B', '测试办事处B', 0, 3, 9120, 1, 0),
('TEST_OFFICE_B_MN', '闽南区域暂代', 0, 4, 9121, 1, 0),
('TEST_OFFICE_B_GX', '岗西区域暂代', 0, 4, 9122, 1, 0),
('TEST_DIV_B', '测试事业部B', 0, 2, 9200, 1, 0),
('TEST_OFFICE_C', '测试办事处C', 0, 3, 9210, 1, 0),
('TEST_OFFICE_D', '测试办事处D', 0, 3, 9220, 1, 0),
('TEST_OFFICE_D_MN', '闽南区域暂代D', 0, 4, 9221, 1, 0),
('TEST_OFFICE_D_GX', '岗西区域暂代D', 0, 4, 9222, 1, 0)
ON DUPLICATE KEY UPDATE
  `dept_name`=VALUES(`dept_name`),
  `dept_type`=VALUES(`dept_type`),
  `sort_no`=VALUES(`sort_no`),
  `dept_status`=1,
  `is_deleted`=0,
  `update_time`=CURRENT_TIMESTAMP;

UPDATE `sys_dept` child
JOIN `sys_dept` parent ON parent.`dept_code`='TEST_DIV_A'
SET child.`parent_id`=parent.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`dept_code` IN ('TEST_OFFICE_A', 'TEST_OFFICE_B');

UPDATE `sys_dept` child
JOIN `sys_dept` parent ON parent.`dept_code`='TEST_OFFICE_B'
SET child.`parent_id`=parent.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`dept_code` IN ('TEST_OFFICE_B_MN', 'TEST_OFFICE_B_GX');

UPDATE `sys_dept` child
JOIN `sys_dept` parent ON parent.`dept_code`='TEST_DIV_B'
SET child.`parent_id`=parent.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`dept_code` IN ('TEST_OFFICE_C', 'TEST_OFFICE_D');

UPDATE `sys_dept` child
JOIN `sys_dept` parent ON parent.`dept_code`='TEST_OFFICE_D'
SET child.`parent_id`=parent.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`dept_code` IN ('TEST_OFFICE_D_MN', 'TEST_OFFICE_D_GX');

INSERT INTO `sys_user` (`employee_no`, `username`, `mobile`, `gender`, `position_name`, `job_title`, `dept_id`, `division_id`, `office_id`, `manager_user_id`, `user_status`, `is_deleted`)
VALUES
('TESTA_DD', '王刚', '13910000001', 1, '测试事业部A总监', '事业部总监', 0, 0, 0, 0, 1, 0),
('TESTA_OM_A', '赵明', '13910000002', 1, '测试办事处A经理', '办事处经理', 0, 0, 0, 0, 1, 0),
('TESTA_SD_A', '李晨', '13910000003', 1, '销售主任A', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTA_SD_B', '周雨', '13910000004', 2, '销售主任B', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTA_TEMP_B1', '吴江中', '13910000005', 1, '闽南区域暂代', '办事处负责人（代管）', 0, 0, 0, 0, 1, 0),
('TESTA_SD_C', '陈南', '13910000006', 1, '销售主任C', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTA_SD_D', '林海', '13910000007', 1, '销售主任D', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTA_TEMP_B2', '吴莲玉', '13910000008', 2, '岗西区域暂代', '办事处负责人（代管）', 0, 0, 0, 0, 1, 0),
('TESTA_SD_E', '黄峰', '13910000009', 1, '销售主任E', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTA_SD_F', '郑川', '13910000010', 1, '销售主任F', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTB_DD', '张强', '13910000011', 1, '测试事业部B总监', '事业部总监', 0, 0, 0, 0, 1, 0),
('TESTB_OM_C', '钱峰', '13910000012', 1, '测试办事处C经理', '办事处经理', 0, 0, 0, 0, 1, 0),
('TESTB_SD_A2', '孙安', '13910000013', 1, '销售主任A2', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTB_SD_B2', '冯博', '13910000014', 1, '销售主任B2', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTB_TEMP_D1', '杜明南', '13910000015', 1, '闽南区域暂代D', '办事处负责人（代管）', 0, 0, 0, 0, 1, 0),
('TESTB_SD_C2', '顾成', '13910000016', 1, '销售主任C2', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTB_SD_C3', '韩立', '13910000017', 1, '销售主任C3', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTB_TEMP_D2', '高西宁', '13910000018', 1, '岗西区域暂代D', '办事处负责人（代管）', 0, 0, 0, 0, 1, 0),
('TESTB_SD_C5', '彭辰', '13910000019', 1, '销售主任C5', '销售主任', 0, 0, 0, 0, 1, 0),
('TESTB_SD_C6', '罗飞', '13910000020', 1, '销售主任C6', '销售主任', 0, 0, 0, 0, 1, 0)
ON DUPLICATE KEY UPDATE
  `username`=VALUES(`username`),
  `mobile`=VALUES(`mobile`),
  `gender`=VALUES(`gender`),
  `position_name`=VALUES(`position_name`),
  `job_title`=VALUES(`job_title`),
  `user_status`=1,
  `is_deleted`=0,
  `update_time`=CURRENT_TIMESTAMP;

UPDATE `sys_user` u
JOIN `sys_dept` d ON d.`dept_code`='TEST_DIV_A'
SET u.`dept_id`=d.`id`, u.`division_id`=d.`id`, u.`office_id`=0, u.`update_time`=CURRENT_TIMESTAMP
WHERE u.`employee_no`='TESTA_DD';

UPDATE `sys_user` u
JOIN `sys_dept` office ON office.`dept_code`='TEST_OFFICE_A'
JOIN `sys_dept` divd ON divd.`dept_code`='TEST_DIV_A'
SET u.`dept_id`=office.`id`, u.`division_id`=divd.`id`, u.`office_id`=office.`id`, u.`update_time`=CURRENT_TIMESTAMP
WHERE u.`employee_no` IN ('TESTA_OM_A', 'TESTA_SD_A', 'TESTA_SD_B');

UPDATE `sys_user` u
JOIN `sys_dept` office ON office.`dept_code`='TEST_OFFICE_B'
JOIN `sys_dept` divd ON divd.`dept_code`='TEST_DIV_A'
SET u.`dept_id`=office.`id`, u.`division_id`=divd.`id`, u.`office_id`=office.`id`, u.`update_time`=CURRENT_TIMESTAMP
WHERE u.`employee_no` IN ('TESTA_TEMP_B1', 'TESTA_SD_C', 'TESTA_SD_D', 'TESTA_TEMP_B2', 'TESTA_SD_E', 'TESTA_SD_F');

UPDATE `sys_user` u
JOIN `sys_dept` d ON d.`dept_code`='TEST_DIV_B'
SET u.`dept_id`=d.`id`, u.`division_id`=d.`id`, u.`office_id`=0, u.`update_time`=CURRENT_TIMESTAMP
WHERE u.`employee_no`='TESTB_DD';

UPDATE `sys_user` u
JOIN `sys_dept` office ON office.`dept_code`='TEST_OFFICE_C'
JOIN `sys_dept` divd ON divd.`dept_code`='TEST_DIV_B'
SET u.`dept_id`=office.`id`, u.`division_id`=divd.`id`, u.`office_id`=office.`id`, u.`update_time`=CURRENT_TIMESTAMP
WHERE u.`employee_no` IN ('TESTB_OM_C', 'TESTB_SD_A2', 'TESTB_SD_B2');

UPDATE `sys_user` u
JOIN `sys_dept` office ON office.`dept_code`='TEST_OFFICE_D'
JOIN `sys_dept` divd ON divd.`dept_code`='TEST_DIV_B'
SET u.`dept_id`=office.`id`, u.`division_id`=divd.`id`, u.`office_id`=office.`id`, u.`update_time`=CURRENT_TIMESTAMP
WHERE u.`employee_no` IN ('TESTB_TEMP_D1', 'TESTB_SD_C2', 'TESTB_SD_C3', 'TESTB_TEMP_D2', 'TESTB_SD_C5', 'TESTB_SD_C6');

UPDATE `sys_user` child
JOIN `sys_user` manager ON manager.`employee_no`='TESTA_DD'
SET child.`manager_user_id`=manager.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`employee_no` IN ('TESTA_OM_A', 'TESTA_TEMP_B1', 'TESTA_TEMP_B2');

UPDATE `sys_user` child
JOIN `sys_user` manager ON manager.`employee_no`='TESTA_OM_A'
SET child.`manager_user_id`=manager.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`employee_no` IN ('TESTA_SD_A', 'TESTA_SD_B');

UPDATE `sys_user` child
JOIN `sys_user` manager ON manager.`employee_no`='TESTA_TEMP_B1'
SET child.`manager_user_id`=manager.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`employee_no` IN ('TESTA_SD_C', 'TESTA_SD_D');

UPDATE `sys_user` child
JOIN `sys_user` manager ON manager.`employee_no`='TESTA_TEMP_B2'
SET child.`manager_user_id`=manager.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`employee_no` IN ('TESTA_SD_E', 'TESTA_SD_F');

UPDATE `sys_user` child
JOIN `sys_user` manager ON manager.`employee_no`='TESTB_DD'
SET child.`manager_user_id`=manager.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`employee_no` IN ('TESTB_OM_C');

UPDATE `sys_user` child
JOIN `sys_user` manager ON manager.`employee_no`='TESTB_OM_C'
SET child.`manager_user_id`=manager.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`employee_no` IN ('TESTB_SD_A2', 'TESTB_SD_B2');

-- Office D is intentionally cross-managed by Wang Gang for UAT of cross-division temporary management.
UPDATE `sys_user` child
JOIN `sys_user` manager ON manager.`employee_no`='TESTA_DD'
SET child.`manager_user_id`=manager.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`employee_no` IN ('TESTB_TEMP_D1', 'TESTB_TEMP_D2');

UPDATE `sys_user` child
JOIN `sys_user` manager ON manager.`employee_no`='TESTB_TEMP_D1'
SET child.`manager_user_id`=manager.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`employee_no` IN ('TESTB_SD_C2', 'TESTB_SD_C3');

UPDATE `sys_user` child
JOIN `sys_user` manager ON manager.`employee_no`='TESTB_TEMP_D2'
SET child.`manager_user_id`=manager.`id`, child.`update_time`=CURRENT_TIMESTAMP
WHERE child.`employee_no` IN ('TESTB_SD_C5', 'TESTB_SD_C6');

UPDATE `sys_dept` d
JOIN `sys_user` u ON (
  (d.`dept_code`='TEST_DIV_A' AND u.`employee_no`='TESTA_DD')
  OR (d.`dept_code`='TEST_OFFICE_A' AND u.`employee_no`='TESTA_OM_A')
  OR (d.`dept_code`='TEST_OFFICE_B' AND u.`employee_no`='TESTA_DD')
  OR (d.`dept_code`='TEST_DIV_B' AND u.`employee_no`='TESTB_DD')
  OR (d.`dept_code`='TEST_OFFICE_C' AND u.`employee_no`='TESTB_OM_C')
  OR (d.`dept_code`='TEST_OFFICE_D' AND u.`employee_no`='TESTA_DD')
)
SET d.`leader_user_id`=u.`id`, d.`update_time`=CURRENT_TIMESTAMP;

UPDATE `sys_user_role` ur
JOIN `sys_user` u ON u.`id`=ur.`user_id`
JOIN `sys_role` r ON r.`id`=ur.`role_id`
SET ur.`is_deleted`=1, ur.`update_time`=CURRENT_TIMESTAMP
WHERE u.`employee_no` IN (
  'TESTA_DD','TESTA_OM_A','TESTA_SD_A','TESTA_SD_B','TESTA_TEMP_B1','TESTA_SD_C','TESTA_SD_D','TESTA_TEMP_B2','TESTA_SD_E','TESTA_SD_F',
  'TESTB_DD','TESTB_OM_C','TESTB_SD_A2','TESTB_SD_B2','TESTB_TEMP_D1','TESTB_SD_C2','TESTB_SD_C3','TESTB_TEMP_D2','TESTB_SD_C5','TESTB_SD_C6'
)
AND r.`role_code` IN ('ROLE_SALES_DIRECTOR','ROLE_OFFICE_MANAGER','ROLE_DIVISION_DIRECTOR','ROLE_MARKETING_MANAGER');

INSERT INTO `sys_user_role` (`user_id`, `role_id`)
SELECT u.id, r.id
FROM `sys_user` u
JOIN `sys_role` r ON (
  (u.`employee_no` IN ('TESTA_DD','TESTB_DD') AND r.`role_code`='ROLE_DIVISION_DIRECTOR')
  OR (u.`employee_no` IN ('TESTA_OM_A','TESTA_TEMP_B1','TESTA_TEMP_B2','TESTB_OM_C','TESTB_TEMP_D1','TESTB_TEMP_D2') AND r.`role_code`='ROLE_OFFICE_MANAGER')
  OR (u.`employee_no` IN ('TESTA_SD_A','TESTA_SD_B','TESTA_SD_C','TESTA_SD_D','TESTA_SD_E','TESTA_SD_F','TESTB_SD_A2','TESTB_SD_B2','TESTB_SD_C2','TESTB_SD_C3','TESTB_SD_C5','TESTB_SD_C6') AND r.`role_code`='ROLE_SALES_DIRECTOR')
)
WHERE u.`is_deleted`=0 AND r.`is_deleted`=0 AND r.`role_status`=1
ON DUPLICATE KEY UPDATE `is_deleted`=0, `update_time`=CURRENT_TIMESTAMP;

INSERT INTO `sys_user_relation` (`relation_type`, `manager_user_id`, `subordinate_user_id`, `dept_id`, `relation_status`, `remark`)
SELECT 2, manager.id, subordinate.id, dept.id, 1, 'UAT temporary management relation'
FROM `sys_user` manager
JOIN `sys_user` subordinate ON (
  (manager.`employee_no`='TESTA_DD' AND subordinate.`employee_no` IN ('TESTA_TEMP_B1','TESTA_TEMP_B2','TESTB_TEMP_D1','TESTB_TEMP_D2'))
  OR (manager.`employee_no`='TESTA_TEMP_B1' AND subordinate.`employee_no` IN ('TESTA_SD_C','TESTA_SD_D'))
  OR (manager.`employee_no`='TESTA_TEMP_B2' AND subordinate.`employee_no` IN ('TESTA_SD_E','TESTA_SD_F'))
  OR (manager.`employee_no`='TESTB_TEMP_D1' AND subordinate.`employee_no` IN ('TESTB_SD_C2','TESTB_SD_C3'))
  OR (manager.`employee_no`='TESTB_TEMP_D2' AND subordinate.`employee_no` IN ('TESTB_SD_C5','TESTB_SD_C6'))
)
JOIN `sys_dept` dept ON dept.`id`=subordinate.`office_id`
WHERE manager.`is_deleted`=0 AND subordinate.`is_deleted`=0
  AND NOT EXISTS (
    SELECT 1 FROM `sys_user_relation` existing
    WHERE existing.`manager_user_id`=manager.`id`
      AND existing.`subordinate_user_id`=subordinate.`id`
      AND existing.`relation_type`=2
      AND existing.`is_deleted`=0
  );

-- Clear previous accidental default sales role from non-sales Feishu users.
UPDATE `sys_user_role` ur
JOIN `sys_user` u ON u.`id`=ur.`user_id`
JOIN `sys_role` r ON r.`id`=ur.`role_id` AND r.`role_code`='ROLE_SALES_DIRECTOR'
LEFT JOIN `sys_dept` d ON d.`id`=u.`dept_id` AND d.`is_deleted`=0
LEFT JOIN `sys_dept` p1 ON p1.`id`=d.`parent_id` AND p1.`is_deleted`=0
LEFT JOIN `sys_dept` p2 ON p2.`id`=p1.`parent_id` AND p2.`is_deleted`=0
SET ur.`is_deleted`=1, ur.`update_time`=CURRENT_TIMESTAMP
WHERE ur.`is_deleted`=0
  AND u.`employee_no` NOT LIKE 'TEST%'
  AND u.`employee_no` NOT IN ('SD001')
  AND CONCAT_WS('/', d.`dept_name`, p1.`dept_name`, p2.`dept_name`) NOT LIKE '%饮料事业一部%'
  AND CONCAT_WS('/', d.`dept_name`, p1.`dept_name`, p2.`dept_name`) NOT LIKE '%饮料事业二部%'
  AND CONCAT_WS('/', d.`dept_name`, p1.`dept_name`, p2.`dept_name`) NOT LIKE '%夜经济事业一部%'
  AND CONCAT_WS('/', d.`dept_name`, p1.`dept_name`, p2.`dept_name`) NOT LIKE '%夜经济事业二部%';
