package com.xianjin.spm.org.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * 组织部门实体，对应 sys_dept 表，邻接表结构（parent_id）。
 */
@TableName("sys_dept")
public class SysDept extends BaseEntity {

    private String deptCode;
    private String deptName;
    private Long parentId;
    private Integer deptType;
    private Long leaderUserId;
    private Integer sortNo;
    private Integer deptStatus;
    private String feishuDeptId;
    private String hrDeptId;

    public String getDeptCode() { return deptCode; }
    public void setDeptCode(String deptCode) { this.deptCode = deptCode; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public Integer getDeptType() { return deptType; }
    public void setDeptType(Integer deptType) { this.deptType = deptType; }
    public Long getLeaderUserId() { return leaderUserId; }
    public void setLeaderUserId(Long leaderUserId) { this.leaderUserId = leaderUserId; }
    public Integer getSortNo() { return sortNo; }
    public void setSortNo(Integer sortNo) { this.sortNo = sortNo; }
    public Integer getDeptStatus() { return deptStatus; }
    public void setDeptStatus(Integer deptStatus) { this.deptStatus = deptStatus; }
    public String getFeishuDeptId() { return feishuDeptId; }
    public void setFeishuDeptId(String feishuDeptId) { this.feishuDeptId = feishuDeptId; }
    public String getHrDeptId() { return hrDeptId; }
    public void setHrDeptId(String hrDeptId) { this.hrDeptId = hrDeptId; }
}
