package com.xianjin.spm.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * AI Agent 配置实体，对应 ai_agent_config 表。skill_codes 为逗号分隔字符串。
 */
@TableName("ai_agent_config")
public class AiAgentConfig extends BaseEntity {
    private String agentCode;
    private String agentName;
    private String agentType;
    private String description;
    private String modelCode;
    private String promptTemplateCode;
    private String skillCodes;
    private Integer timeoutSeconds;
    private Integer maxRetryCount;
    private Integer agentStatus;

    public String getAgentCode() { return agentCode; }
    public void setAgentCode(String agentCode) { this.agentCode = agentCode; }
    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }
    public String getAgentType() { return agentType; }
    public void setAgentType(String agentType) { this.agentType = agentType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getModelCode() { return modelCode; }
    public void setModelCode(String modelCode) { this.modelCode = modelCode; }
    public String getPromptTemplateCode() { return promptTemplateCode; }
    public void setPromptTemplateCode(String promptTemplateCode) { this.promptTemplateCode = promptTemplateCode; }
    public String getSkillCodes() { return skillCodes; }
    public void setSkillCodes(String skillCodes) { this.skillCodes = skillCodes; }
    public Integer getTimeoutSeconds() { return timeoutSeconds; }
    public void setTimeoutSeconds(Integer timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
    public Integer getMaxRetryCount() { return maxRetryCount; }
    public void setMaxRetryCount(Integer maxRetryCount) { this.maxRetryCount = maxRetryCount; }
    public Integer getAgentStatus() { return agentStatus; }
    public void setAgentStatus(Integer agentStatus) { this.agentStatus = agentStatus; }
}
