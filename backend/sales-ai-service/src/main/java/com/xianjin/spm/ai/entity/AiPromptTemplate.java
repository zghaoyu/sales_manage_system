package com.xianjin.spm.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * AI Prompt 模板实体，对应 ai_prompt_template 表。input_schema/output_schema 以字符串承载。
 */
@TableName("ai_prompt_template")
public class AiPromptTemplate extends BaseEntity {
    private String templateCode;
    private String templateName;
    private String templateType;
    private String templateContent;
    private String inputSchema;
    private String outputSchema;
    private Integer versionNo;
    private Integer templateStatus;
    private String remark;

    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public String getTemplateType() { return templateType; }
    public void setTemplateType(String templateType) { this.templateType = templateType; }
    public String getTemplateContent() { return templateContent; }
    public void setTemplateContent(String templateContent) { this.templateContent = templateContent; }
    public String getInputSchema() { return inputSchema; }
    public void setInputSchema(String inputSchema) { this.inputSchema = inputSchema; }
    public String getOutputSchema() { return outputSchema; }
    public void setOutputSchema(String outputSchema) { this.outputSchema = outputSchema; }
    public Integer getVersionNo() { return versionNo; }
    public void setVersionNo(Integer versionNo) { this.versionNo = versionNo; }
    public Integer getTemplateStatus() { return templateStatus; }
    public void setTemplateStatus(Integer templateStatus) { this.templateStatus = templateStatus; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
