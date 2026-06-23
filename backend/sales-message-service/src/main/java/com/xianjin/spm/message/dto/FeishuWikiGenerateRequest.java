package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 从业务来源生成知识文档请求。
 *
 * @param sourceType 来源类型
 * @param sourceId 来源 ID
 * @param targetNodeId 目标节点 ID
 */
@Schema(description = "从业务来源生成知识文档请求")
public record FeishuWikiGenerateRequest(
        @Schema(description = "来源类型：DAILY_POST、EXCELLENT_CASE、MEETING、AI_GENERATED", example = "EXCELLENT_CASE")
        @NotBlank(message = "sourceType不能为空")
        String sourceType,

        @Schema(description = "来源 ID", example = "1001")
        @NotNull(message = "sourceId不能为空")
        Long sourceId,

        @Schema(description = "目标知识库节点 ID", example = "1")
        Long targetNodeId) {
}
