package com.xianjin.spm.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.math.BigDecimal;

/**
 * AI 评分规则配置实体，对应 ai_score_rule_config 表。
 */
@TableName("ai_score_rule_config")
public class AiScoreRuleConfig extends BaseEntity {
    private String ruleCode;
    private String ruleName;
    private String sceneType;
    private String dimensionCode;
    private String dimensionName;
    private BigDecimal weight;
    private String scoreStandard;
    private String deductRule;
    private Integer ruleStatus;

    public String getRuleCode() { return ruleCode; }
    public void setRuleCode(String ruleCode) { this.ruleCode = ruleCode; }
    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }
    public String getSceneType() { return sceneType; }
    public void setSceneType(String sceneType) { this.sceneType = sceneType; }
    public String getDimensionCode() { return dimensionCode; }
    public void setDimensionCode(String dimensionCode) { this.dimensionCode = dimensionCode; }
    public String getDimensionName() { return dimensionName; }
    public void setDimensionName(String dimensionName) { this.dimensionName = dimensionName; }
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }
    public String getScoreStandard() { return scoreStandard; }
    public void setScoreStandard(String scoreStandard) { this.scoreStandard = scoreStandard; }
    public String getDeductRule() { return deductRule; }
    public void setDeductRule(String deductRule) { this.deductRule = deductRule; }
    public Integer getRuleStatus() { return ruleStatus; }
    public void setRuleStatus(Integer ruleStatus) { this.ruleStatus = ruleStatus; }
}
