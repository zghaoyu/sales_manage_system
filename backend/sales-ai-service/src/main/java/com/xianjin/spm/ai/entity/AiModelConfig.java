package com.xianjin.spm.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.math.BigDecimal;

/**
 * AI 模型配置实体，对应 ai_model_config 表。
 */
@TableName("ai_model_config")
public class AiModelConfig extends BaseEntity {
    private String modelCode;
    private String modelName;
    private String provider;
    private String apiBaseUrl;
    private String apiKeySecretRef;
    private String modelVersion;
    private BigDecimal temperature;
    private Integer maxTokens;
    private Integer modelStatus;

    public String getModelCode() { return modelCode; }
    public void setModelCode(String modelCode) { this.modelCode = modelCode; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getApiBaseUrl() { return apiBaseUrl; }
    public void setApiBaseUrl(String apiBaseUrl) { this.apiBaseUrl = apiBaseUrl; }
    public String getApiKeySecretRef() { return apiKeySecretRef; }
    public void setApiKeySecretRef(String apiKeySecretRef) { this.apiKeySecretRef = apiKeySecretRef; }
    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }
    public BigDecimal getTemperature() { return temperature; }
    public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }
    public Integer getMaxTokens() { return maxTokens; }
    public void setMaxTokens(Integer maxTokens) { this.maxTokens = maxTokens; }
    public Integer getModelStatus() { return modelStatus; }
    public void setModelStatus(Integer modelStatus) { this.modelStatus = modelStatus; }
}
