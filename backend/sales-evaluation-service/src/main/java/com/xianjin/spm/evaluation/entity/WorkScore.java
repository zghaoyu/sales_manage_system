package com.xianjin.spm.evaluation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.math.BigDecimal;

/**
 * 周/月评分实体，对应 work_score 表。
 */
@TableName("work_score")
public class WorkScore extends BaseEntity {
    private Integer scorePeriod;
    private String periodCode;
    private Long userId;
    private Long evaluatorUserId;
    private Long divisionId;
    private Long officeId;
    private BigDecimal planScore;
    private BigDecimal resultScore;
    private BigDecimal targetScore;
    private BigDecimal projectScore;
    private BigDecimal attitudeScore;
    private BigDecimal collaborationScore;
    private BigDecimal totalScore;
    private BigDecimal managerAdjustScore;
    private BigDecimal finalScore;
    private String scoreComment;
    private Integer scoreStatus;

    public Integer getScorePeriod() { return scorePeriod; }
    public void setScorePeriod(Integer scorePeriod) { this.scorePeriod = scorePeriod; }
    public String getPeriodCode() { return periodCode; }
    public void setPeriodCode(String periodCode) { this.periodCode = periodCode; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getEvaluatorUserId() { return evaluatorUserId; }
    public void setEvaluatorUserId(Long evaluatorUserId) { this.evaluatorUserId = evaluatorUserId; }
    public Long getDivisionId() { return divisionId; }
    public void setDivisionId(Long divisionId) { this.divisionId = divisionId; }
    public Long getOfficeId() { return officeId; }
    public void setOfficeId(Long officeId) { this.officeId = officeId; }
    public BigDecimal getPlanScore() { return planScore; }
    public void setPlanScore(BigDecimal planScore) { this.planScore = planScore; }
    public BigDecimal getResultScore() { return resultScore; }
    public void setResultScore(BigDecimal resultScore) { this.resultScore = resultScore; }
    public BigDecimal getTargetScore() { return targetScore; }
    public void setTargetScore(BigDecimal targetScore) { this.targetScore = targetScore; }
    public BigDecimal getProjectScore() { return projectScore; }
    public void setProjectScore(BigDecimal projectScore) { this.projectScore = projectScore; }
    public BigDecimal getAttitudeScore() { return attitudeScore; }
    public void setAttitudeScore(BigDecimal attitudeScore) { this.attitudeScore = attitudeScore; }
    public BigDecimal getCollaborationScore() { return collaborationScore; }
    public void setCollaborationScore(BigDecimal collaborationScore) { this.collaborationScore = collaborationScore; }
    public BigDecimal getTotalScore() { return totalScore; }
    public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }
    public BigDecimal getManagerAdjustScore() { return managerAdjustScore; }
    public void setManagerAdjustScore(BigDecimal managerAdjustScore) { this.managerAdjustScore = managerAdjustScore; }
    public BigDecimal getFinalScore() { return finalScore; }
    public void setFinalScore(BigDecimal finalScore) { this.finalScore = finalScore; }
    public String getScoreComment() { return scoreComment; }
    public void setScoreComment(String scoreComment) { this.scoreComment = scoreComment; }
    public Integer getScoreStatus() { return scoreStatus; }
    public void setScoreStatus(Integer scoreStatus) { this.scoreStatus = scoreStatus; }
}
