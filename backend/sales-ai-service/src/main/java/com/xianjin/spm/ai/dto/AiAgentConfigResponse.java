package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * AI Agent配置响应。
 *
 * @param id Agent配置ID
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
@Schema(description = "AI Agent配置响应")
public record AiAgentConfigResponse(
        @Schema(description = "Agent配置ID", example = "1")
        Long id,
        @Schema(description = "Agent编码", example = "PLAN_RESULT_COMPARE_AGENT")
        String agentCode,
        @Schema(description = "Agent名称", example = "计划结果比对Agent")
        String agentName,
        @Schema(description = "Agent类型", example = "PLAN_COMPARE")
        String agentType,
        @Schema(description = "Agent描述", example = "二期启用，用于计划与结果一致性分析")
        String description,
        @Schema(description = "默认模型编码", example = "MOCK_MODEL")
        String modelCode,
        @Schema(description = "默认Prompt模板编码", example = "PLAN_COMPARE_V1")
        String promptTemplateCode,
        @Schema(description = "可用Skill编码列表", example = "[\"DATA_QUERY\", \"RULE_CHECK\"]")
        List<String> skillCodes,
        @Schema(description = "超时时间秒", example = "60")
        Integer timeoutSeconds,
        @Schema(description = "最大重试次数", example = "3")
        Integer maxRetryCount,
        @Schema(description = "状态：0禁用，1启用", example = "1")
        Integer agentStatus
) {
}
