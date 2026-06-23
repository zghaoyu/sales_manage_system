package com.xianjin.spm.evaluation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分汇总实体，对应 point_summary 表。
 */
@TableName("point_summary")
public class PointSummary extends BaseEntity {
    private String pointPeriod;
    private Long userId;
    private String employeeNo;
    private Long divisionId;
    private Long officeId;
    private BigDecimal earnedPoints;
    private BigDecimal deductedPoints;
    private BigDecimal totalPoints;
    private Integer detailCount;
    private Integer rankNo;
    private LocalDateTime lastPointTime;
    private Integer summaryStatus;

    public String getPointPeriod() { return pointPeriod; }
    public void setPointPeriod(String pointPeriod) { this.pointPeriod = pointPeriod; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public Long getDivisionId() { return divisionId; }
    public void setDivisionId(Long divisionId) { this.divisionId = divisionId; }
    public Long getOfficeId() { return officeId; }
    public void setOfficeId(Long officeId) { this.officeId = officeId; }
    public BigDecimal getEarnedPoints() { return earnedPoints; }
    public void setEarnedPoints(BigDecimal earnedPoints) { this.earnedPoints = earnedPoints; }
    public BigDecimal getDeductedPoints() { return deductedPoints; }
    public void setDeductedPoints(BigDecimal deductedPoints) { this.deductedPoints = deductedPoints; }
    public BigDecimal getTotalPoints() { return totalPoints; }
    public void setTotalPoints(BigDecimal totalPoints) { this.totalPoints = totalPoints; }
    public Integer getDetailCount() { return detailCount; }
    public void setDetailCount(Integer detailCount) { this.detailCount = detailCount; }
    public Integer getRankNo() { return rankNo; }
    public void setRankNo(Integer rankNo) { this.rankNo = rankNo; }
    public LocalDateTime getLastPointTime() { return lastPointTime; }
    public void setLastPointTime(LocalDateTime lastPointTime) { this.lastPointTime = lastPointTime; }
    public Integer getSummaryStatus() { return summaryStatus; }
    public void setSummaryStatus(Integer summaryStatus) { this.summaryStatus = summaryStatus; }
}
