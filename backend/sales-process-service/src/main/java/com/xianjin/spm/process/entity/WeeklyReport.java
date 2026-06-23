package com.xianjin.spm.process.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("weekly_report")
public class WeeklyReport extends BaseEntity {
    private String reportNo;
    private String periodCode;
    private Long userId;
    private Long divisionId;
    private Long officeId;
    private LocalDate weekStartDate;
    private LocalDate weekEndDate;
    private String targetSummary;
    private String workSummary;
    private String achievementSummary;
    private String problemSummary;
    private String nextWeekPlan;
    private LocalDateTime submitTime;
    private Integer reportStatus;
    private String managerComment;
    private Long managerUserId;
    private LocalDateTime managerCommentTime;

    public String getReportNo() { return reportNo; }
    public void setReportNo(String reportNo) { this.reportNo = reportNo; }
    public String getPeriodCode() { return periodCode; }
    public void setPeriodCode(String periodCode) { this.periodCode = periodCode; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getDivisionId() { return divisionId; }
    public void setDivisionId(Long divisionId) { this.divisionId = divisionId; }
    public Long getOfficeId() { return officeId; }
    public void setOfficeId(Long officeId) { this.officeId = officeId; }
    public LocalDate getWeekStartDate() { return weekStartDate; }
    public void setWeekStartDate(LocalDate weekStartDate) { this.weekStartDate = weekStartDate; }
    public LocalDate getWeekEndDate() { return weekEndDate; }
    public void setWeekEndDate(LocalDate weekEndDate) { this.weekEndDate = weekEndDate; }
    public String getTargetSummary() { return targetSummary; }
    public void setTargetSummary(String targetSummary) { this.targetSummary = targetSummary; }
    public String getWorkSummary() { return workSummary; }
    public void setWorkSummary(String workSummary) { this.workSummary = workSummary; }
    public String getAchievementSummary() { return achievementSummary; }
    public void setAchievementSummary(String achievementSummary) { this.achievementSummary = achievementSummary; }
    public String getProblemSummary() { return problemSummary; }
    public void setProblemSummary(String problemSummary) { this.problemSummary = problemSummary; }
    public String getNextWeekPlan() { return nextWeekPlan; }
    public void setNextWeekPlan(String nextWeekPlan) { this.nextWeekPlan = nextWeekPlan; }
    public LocalDateTime getSubmitTime() { return submitTime; }
    public void setSubmitTime(LocalDateTime submitTime) { this.submitTime = submitTime; }
    public Integer getReportStatus() { return reportStatus; }
    public void setReportStatus(Integer reportStatus) { this.reportStatus = reportStatus; }
    public String getManagerComment() { return managerComment; }
    public void setManagerComment(String managerComment) { this.managerComment = managerComment; }
    public Long getManagerUserId() { return managerUserId; }
    public void setManagerUserId(Long managerUserId) { this.managerUserId = managerUserId; }
    public LocalDateTime getManagerCommentTime() { return managerCommentTime; }
    public void setManagerCommentTime(LocalDateTime managerCommentTime) { this.managerCommentTime = managerCommentTime; }
}
