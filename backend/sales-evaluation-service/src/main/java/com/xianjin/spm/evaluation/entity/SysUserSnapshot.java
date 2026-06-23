package com.xianjin.spm.evaluation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * Minimal user organization snapshot used by score and point writes.
 */
@TableName("sys_user")
public class SysUserSnapshot extends BaseEntity {
    private String employeeNo;
    private Long divisionId;
    private Long officeId;

    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public Long getDivisionId() { return divisionId; }
    public void setDivisionId(Long divisionId) { this.divisionId = divisionId; }
    public Long getOfficeId() { return officeId; }
    public void setOfficeId(Long officeId) { this.officeId = officeId; }
}
