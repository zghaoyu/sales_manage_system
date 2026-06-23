package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * AI经营问答请求。
 *
 * @param question 用户问题
 * @param scopeType 数据范围类型
 * @param scopeId 数据范围ID
 */
@Schema(description = "AI经营问答请求")
public record AiChatRequest(
        @Schema(description = "用户问题", example = "为什么事业二部落后？")
        @NotBlank(message = "question不能为空")
        String question,
        @Schema(description = "数据范围类型：SELF、OFFICE、DIVISION、ALL", example = "ALL")
        String scopeType,
        @Schema(description = "数据范围ID", example = "0")
        Long scopeId
) {
}
