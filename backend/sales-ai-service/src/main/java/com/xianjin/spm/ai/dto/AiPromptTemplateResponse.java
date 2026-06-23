package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI Prompt模板响应。
 *
 * @param id Prompt模板ID
 * @param templateCode 模板编码
 * @param templateName 模板名称
 * @param templateType 模板类型
 * @param templateContent 模板内容
 * @param inputSchema 输入Schema
 * @param outputSchema 输出Schema
 * @param versionNo 模板版本号
 * @param templateStatus 状态：0禁用，1启用
 * @param remark 备注
 */
@Schema(description = "AI Prompt模板响应")
public record AiPromptTemplateResponse(
        @Schema(description = "Prompt模板ID", example = "1")
        Long id,
        @Schema(description = "模板编码", example = "PLAN_COMPARE_V1")
        String templateCode,
        @Schema(description = "模板名称", example = "计划结果比对Prompt")
        String templateName,
        @Schema(description = "模板类型", example = "PLAN_COMPARE")
        String templateType,
        @Schema(description = "模板内容", example = "请根据销售主任计划和结果进行一致性分析")
        String templateContent,
        @Schema(description = "输入Schema", example = "{\"plan\":\"string\",\"result\":\"string\"}")
        String inputSchema,
        @Schema(description = "输出Schema", example = "{\"matchRate\":\"number\"}")
        String outputSchema,
        @Schema(description = "模板版本号", example = "1")
        Integer versionNo,
        @Schema(description = "状态：0禁用，1启用", example = "1")
        Integer templateStatus,
        @Schema(description = "备注", example = "二期真实模型接入后启用")
        String remark
) {
}
