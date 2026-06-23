package com.xianjin.spm.org.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.time.LocalDateTime;

/**
 * 系统用户实体，对应 sys_user 表。
 *
 * <p>WHY: 统一身份键为 employee_no（见 AGENTS 第8章），飞书/HR 身份字段仅做映射存储，
 * 不作为业务主键。</p>
 */
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private String employeeNo;
    private String username;
    private String mobile;
    private String email;
    private Integer gender;
    private String positionName;
    private String jobTitle;
    private Long deptId;
    private Long divisionId;
    private Long officeId;
    private Long managerUserId;
    private String feishuUserId;
    private String feishuOpenId;
    private String feishuUnionId;
    private String hrUserId;
    private Integer userStatus;
    private LocalDateTime lastLoginTime;

    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }
    public String getPositionName() { return positionName; }
    public void setPositionName(String positionName) { this.positionName = positionName; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public Long getDeptId() { return deptId; }
    public void setDeptId(Long deptId) { this.deptId = deptId; }
    public Long getDivisionId() { return divisionId; }
    public void setDivisionId(Long divisionId) { this.divisionId = divisionId; }
    public Long getOfficeId() { return officeId; }
    public void setOfficeId(Long officeId) { this.officeId = officeId; }
    public Long getManagerUserId() { return managerUserId; }
    public void setManagerUserId(Long managerUserId) { this.managerUserId = managerUserId; }
    public String getFeishuUserId() { return feishuUserId; }
    public void setFeishuUserId(String feishuUserId) { this.feishuUserId = feishuUserId; }
    public String getFeishuOpenId() { return feishuOpenId; }
    public void setFeishuOpenId(String feishuOpenId) { this.feishuOpenId = feishuOpenId; }
    public String getFeishuUnionId() { return feishuUnionId; }
    public void setFeishuUnionId(String feishuUnionId) { this.feishuUnionId = feishuUnionId; }
    public String getHrUserId() { return hrUserId; }
    public void setHrUserId(String hrUserId) { this.hrUserId = hrUserId; }
    public Integer getUserStatus() { return userStatus; }
    public void setUserStatus(Integer userStatus) { this.userStatus = userStatus; }
    public LocalDateTime getLastLoginTime() { return lastLoginTime; }
    public void setLastLoginTime(LocalDateTime lastLoginTime) { this.lastLoginTime = lastLoginTime; }
}
