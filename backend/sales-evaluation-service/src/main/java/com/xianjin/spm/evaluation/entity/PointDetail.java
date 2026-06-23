package com.xianjin.spm.evaluation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 积分明细实体，对应 point_detail 表。
 */
@TableName("point_detail")
public class PointDetail extends BaseEntity {
    private String pointNo;
    private Long userId;
    private String employeeNo;
    private Long divisionId;
    private Long officeId;
    private String pointPeriod;
    private LocalDate pointDate;
    private String pointType;
    private Integer pointDirection;
    private BigDecimal pointValue;
    private String bizType;
    private Long bizId;
    private Long sourceEvaluationId;
    private Long sourceScoreId;
    private Long operatorUserId;
    private String reason;
    private String remark;

    public String getPointNo() { return pointNo; }
    public void setPointNo(String pointNo) { this.pointNo = pointNo; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public Long getDivisionId() { return divisionId; }
    public void setDivisionId(Long divisionId) { this.divisionId = divisionId; }
    public Long getOfficeId() { return officeId; }
    public void setOfficeId(Long officeId) { this.officeId = officeId; }
    public String getPointPeriod() { return pointPeriod; }
    public void setPointPeriod(String pointPeriod) { this.pointPeriod = pointPeriod; }
    public LocalDate getPointDate() { return pointDate; }
    public void setPointDate(LocalDate pointDate) { this.pointDate = pointDate; }
    public String getPointType() { return pointType; }
    public void setPointType(String pointType) { this.pointType = pointType; }
    public Integer getPointDirection() { return pointDirection; }
    public void setPointDirection(Integer pointDirection) { this.pointDirection = pointDirection; }
    public BigDecimal getPointValue() { return pointValue; }
    public void setPointValue(BigDecimal pointValue) { this.pointValue = pointValue; }
    public String getBizType() { return bizType; }
    public void setBizType(String bizType) { this.bizType = bizType; }
    public Long getBizId() { return bizId; }
    public void setBizId(Long bizId) { this.bizId = bizId; }
    public Long getSourceEvaluationId() { return sourceEvaluationId; }
    public void setSourceEvaluationId(Long sourceEvaluationId) { this.sourceEvaluationId = sourceEvaluationId; }
    public Long getSourceScoreId() { return sourceScoreId; }
    public void setSourceScoreId(Long sourceScoreId) { this.sourceScoreId = sourceScoreId; }
    public Long getOperatorUserId() { return operatorUserId; }
    public void setOperatorUserId(Long operatorUserId) { this.operatorUserId = operatorUserId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
