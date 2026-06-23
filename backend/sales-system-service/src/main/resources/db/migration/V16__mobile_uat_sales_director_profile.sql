-- 修正移动端 UAT 销售主任账号资料，确保“我的”页和数据权限联调展示完整组织信息。
UPDATE sys_user sd
JOIN sys_user om ON om.employee_no = 'TESTA_OM_A' AND om.is_deleted = 0
JOIN sys_dept office ON office.dept_code = 'TEST_OFFICE_A' AND office.is_deleted = 0
JOIN sys_dept division ON division.dept_code = 'TEST_DIV_A' AND division.is_deleted = 0
SET sd.position_name = '销售主任联调',
    sd.job_title = '销售主任',
    sd.dept_id = office.id,
    sd.division_id = division.id,
    sd.office_id = office.id,
    sd.manager_user_id = om.id,
    sd.update_by = 0,
    sd.update_time = NOW()
WHERE sd.mobile = '13800000006'
  AND sd.employee_no = 'SD001'
  AND sd.is_deleted = 0;

UPDATE sys_user_relation rel
JOIN sys_user sd ON sd.mobile = '13800000006' AND sd.employee_no = 'SD001' AND sd.is_deleted = 0
SET rel.is_deleted = 1,
    rel.relation_status = 0,
    rel.update_by = 0,
    rel.update_time = NOW()
WHERE rel.subordinate_user_id = sd.id
  AND rel.is_deleted = 0;

INSERT INTO sys_user_relation (
    relation_type,
    manager_user_id,
    subordinate_user_id,
    dept_id,
    relation_status,
    remark,
    create_by,
    update_by
)
SELECT
    1,
    om.id,
    sd.id,
    office.id,
    1,
    'Mobile UAT direct management relation',
    0,
    0
FROM sys_user sd
JOIN sys_user om ON om.employee_no = 'TESTA_OM_A' AND om.is_deleted = 0
JOIN sys_dept office ON office.dept_code = 'TEST_OFFICE_A' AND office.is_deleted = 0
WHERE sd.mobile = '13800000006'
  AND sd.employee_no = 'SD001'
  AND sd.is_deleted = 0
  AND NOT EXISTS (
      SELECT 1
      FROM sys_user_relation existing
      WHERE existing.manager_user_id = om.id
        AND existing.subordinate_user_id = sd.id
        AND existing.dept_id = office.id
        AND existing.is_deleted = 0
  );
