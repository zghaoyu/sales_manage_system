package com.xianjin.spm.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * AI Skill 配置实体，对应 ai_skill_config 表。config_json 以字符串承载。
 */
@TableName("ai_skill_config")
public class AiSkillConfig extends BaseEntity {
    private String skillCode;
    private String skillName;
    private String skillType;
    private String description;
    private String handlerClass;
    private String configJson;
    private Integer skillStatus;

    public String getSkillCode() { return skillCode; }
    public void setSkillCode(String skillCode) { this.skillCode = skillCode; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public String getSkillType() { return skillType; }
    public void setSkillType(String skillType) { this.skillType = skillType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getHandlerClass() { return handlerClass; }
    public void setHandlerClass(String handlerClass) { this.handlerClass = handlerClass; }
    public String getConfigJson() { return configJson; }
    public void setConfigJson(String configJson) { this.configJson = configJson; }
    public Integer getSkillStatus() { return skillStatus; }
    public void setSkillStatus(Integer skillStatus) { this.skillStatus = skillStatus; }
}
