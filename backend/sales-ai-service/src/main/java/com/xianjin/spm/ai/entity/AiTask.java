package com.xianjin.spm.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * AI任务实体，对应 ai_task 表。
 */
@TableName("ai_task")
public class AiTask extends BaseEntity {
    private String taskNo;
    private String taskType;
    private String agentCode;
    private String bizType;
    private Long bizId;
    private String requestJson;
    private String resultJson;
    private String taskStatus;
    private String errorMessage;

    public String getTaskNo() { return taskNo; }
    public void setTaskNo(String taskNo) { this.taskNo = taskNo; }
    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }
    public String getAgentCode() { return agentCode; }
    public void setAgentCode(String agentCode) { this.agentCode = agentCode; }
    public String getBizType() { return bizType; }
    public void setBizType(String bizType) { this.bizType = bizType; }
    public Long getBizId() { return bizId; }
    public void setBizId(Long bizId) { this.bizId = bizId; }
    public String getRequestJson() { return requestJson; }
    public void setRequestJson(String requestJson) { this.requestJson = requestJson; }
    public String getResultJson() { return resultJson; }
    public void setResultJson(String resultJson) { this.resultJson = resultJson; }
    public String getTaskStatus() { return taskStatus; }
    public void setTaskStatus(String taskStatus) { this.taskStatus = taskStatus; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
