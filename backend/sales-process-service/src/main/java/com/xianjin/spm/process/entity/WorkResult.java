package com.xianjin.spm.process.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("work_result")
public class WorkResult extends BaseEntity {
    private String resultNo;
    private Long planId;
    private Long userId;
    private String employeeNo;
    private Long divisionId;
    private Long officeId;
    private LocalDate resultDate;
    private String actualContent;
    private Integer completionStatus;
    private String achievementDesc;
    private LocalDateTime submitTime;
    private Integer auditStatus;
    private Long auditUserId;
    private LocalDateTime auditTime;
    private String auditRemark;

    public String getResultNo() { return resultNo; }
    public void setResultNo(String resultNo) { this.resultNo = resultNo; }
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public Long getDivisionId() { return divisionId; }
    public void setDivisionId(Long divisionId) { this.divisionId = divisionId; }
    public Long getOfficeId() { return officeId; }
    public void setOfficeId(Long officeId) { this.officeId = officeId; }
    public LocalDate getResultDate() { return resultDate; }
    public void setResultDate(LocalDate resultDate) { this.resultDate = resultDate; }
    public String getActualContent() { return actualContent; }
    public void setActualContent(String actualContent) { this.actualContent = actualContent; }
    public Integer getCompletionStatus() { return completionStatus; }
    public void setCompletionStatus(Integer completionStatus) { this.completionStatus = completionStatus; }
    public String getAchievementDesc() { return achievementDesc; }
    public void setAchievementDesc(String achievementDesc) { this.achievementDesc = achievementDesc; }
    public LocalDateTime getSubmitTime() { return submitTime; }
    public void setSubmitTime(LocalDateTime submitTime) { this.submitTime = submitTime; }
    public Integer getAuditStatus() { return auditStatus; }
    public void setAuditStatus(Integer auditStatus) { this.auditStatus = auditStatus; }
    public Long getAuditUserId() { return auditUserId; }
    public void setAuditUserId(Long auditUserId) { this.auditUserId = auditUserId; }
    public LocalDateTime getAuditTime() { return auditTime; }
    public void setAuditTime(LocalDateTime auditTime) { this.auditTime = auditTime; }
    public String getAuditRemark() { return auditRemark; }
    public void setAuditRemark(String auditRemark) { this.auditRemark = auditRemark; }
}
