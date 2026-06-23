package com.xianjin.spm.evaluation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.time.LocalDate;

/**
 * 每日工作评价实体，对应 work_evaluation 表。
 */
@TableName("work_evaluation")
public class WorkEvaluation extends BaseEntity {
    private Long resultId;
    private Long planId;
    private Long evaluatedUserId;
    private Long evaluatorUserId;
    private Long divisionId;
    private Long officeId;
    private LocalDate evaluationDate;
    private String advantage;
    private String problem;
    private String suggestion;
    private String tomorrowRequirement;
    private String evaluationContent;
    private Integer aiGenerated;
    private Integer evaluationStatus;

    public Long getResultId() { return resultId; }
    public void setResultId(Long resultId) { this.resultId = resultId; }
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public Long getEvaluatedUserId() { return evaluatedUserId; }
    public void setEvaluatedUserId(Long evaluatedUserId) { this.evaluatedUserId = evaluatedUserId; }
    public Long getEvaluatorUserId() { return evaluatorUserId; }
    public void setEvaluatorUserId(Long evaluatorUserId) { this.evaluatorUserId = evaluatorUserId; }
    public Long getDivisionId() { return divisionId; }
    public void setDivisionId(Long divisionId) { this.divisionId = divisionId; }
    public Long getOfficeId() { return officeId; }
    public void setOfficeId(Long officeId) { this.officeId = officeId; }
    public LocalDate getEvaluationDate() { return evaluationDate; }
    public void setEvaluationDate(LocalDate evaluationDate) { this.evaluationDate = evaluationDate; }
    public String getAdvantage() { return advantage; }
    public void setAdvantage(String advantage) { this.advantage = advantage; }
    public String getProblem() { return problem; }
    public void setProblem(String problem) { this.problem = problem; }
    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
    public String getTomorrowRequirement() { return tomorrowRequirement; }
    public void setTomorrowRequirement(String tomorrowRequirement) { this.tomorrowRequirement = tomorrowRequirement; }
    public String getEvaluationContent() { return evaluationContent; }
    public void setEvaluationContent(String evaluationContent) { this.evaluationContent = evaluationContent; }
    public Integer getAiGenerated() { return aiGenerated; }
    public void setAiGenerated(Integer aiGenerated) { this.aiGenerated = aiGenerated; }
    public Integer getEvaluationStatus() { return evaluationStatus; }
    public void setEvaluationStatus(Integer evaluationStatus) { this.evaluationStatus = evaluationStatus; }
}
