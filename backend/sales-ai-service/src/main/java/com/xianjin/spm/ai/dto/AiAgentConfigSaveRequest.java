package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * AI Agent配置保存请求。
 *
 * @param id Agent配置ID，为空时新增
 * @param agentCode Agent编码
 * @param agentName Agent名称
 * @param agentType Agent类型
 * @param description Agent描述
 * @param modelCode 默认模型编码
 * @param promptTemplateCode 默认Prompt模板编码
 * @param skillCodes 可用Skill编码列表
 * @param timeoutSeconds 超时时间秒
 * @param maxRetryCount 最大重试次数
 * @param agentStatus 状态：0禁用，1启用
 */
@Schema(description = "AI Agent配置保存请求")
public record AiAgentConfigSaveRequest(
        @Schema(description = "Agent配置ID，新增时为空", example = "1")
        Long id,
        @Schema(description = "Agent编码", example = "BUSINESS_ANALYSIS_AGENT")
        @NotBlank(message = "agentCode不能为空")
        String agentCode,
        @Schema(description = "Agent名称", example = "经营分析Agent")
        @NotBlank(message = "agentName不能为空")
        String agentName,
        @Schema(description = "Agent类型", example = "BUSINESS_ANALYSIS")
        @NotBlank(message = "agentType不能为空")
        String agentType,
        @Schema(description = "Agent描述", example = "用于经营分析")
        String description,
        @Schema(description = "默认模型编码", example = "MOCK_MODEL")
        String modelCode,
        @Schema(description = "默认Prompt模板编码", example = "TPL_BUSINESS_ANALYSIS")
        String promptTemplateCode,
        @Schema(description = "可用Skill编码列表", example = "[\"SKILL_QUERY_INDICATOR\"]")
        List<String> skillCodes,
        @Schema(description = "超时时间秒", example = "60")
        Integer timeoutSeconds,
        @Schema(description = "最大重试次数", example = "3")
        Integer maxRetryCount,
        @Schema(description = "状态：0禁用，1启用", example = "1")
        Integer agentStatus
) {
}
