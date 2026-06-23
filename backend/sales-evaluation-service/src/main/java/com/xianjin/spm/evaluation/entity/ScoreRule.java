package com.xianjin.spm.evaluation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 评分规则实体，对应 score_rule 表。
 */
@TableName("score_rule")
public class ScoreRule extends BaseEntity {
    private String ruleCode;
    private String ruleName;
    private Integer ruleType;
    private BigDecimal weight;
    private String formula;
    private Integer ruleStatus;
    private LocalDate effectiveStart;
    private LocalDate effectiveEnd;

    public String getRuleCode() { return ruleCode; }
    public void setRuleCode(String ruleCode) { this.ruleCode = ruleCode; }
    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }
    public Integer getRuleType() { return ruleType; }
    public void setRuleType(Integer ruleType) { this.ruleType = ruleType; }
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }
    public String getFormula() { return formula; }
    public void setFormula(String formula) { this.formula = formula; }
    public Integer getRuleStatus() { return ruleStatus; }
    public void setRuleStatus(Integer ruleStatus) { this.ruleStatus = ruleStatus; }
    public LocalDate getEffectiveStart() { return effectiveStart; }
    public void setEffectiveStart(LocalDate effectiveStart) { this.effectiveStart = effectiveStart; }
    public LocalDate getEffectiveEnd() { return effectiveEnd; }
    public void setEffectiveEnd(LocalDate effectiveEnd) { this.effectiveEnd = effectiveEnd; }
}
