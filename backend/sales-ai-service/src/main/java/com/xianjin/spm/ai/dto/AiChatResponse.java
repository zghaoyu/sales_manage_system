package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * AI经营问答响应。
 *
 * @param question 用户问题
 * @param answer 回答内容
 * @param reasons 原因列表
 * @param suggestions 建议列表
 * @param dataSources 数据来源说明
 * @param modelName 模型名称
 * @param mock 是否mock结果
 */
@Schema(description = "AI经营问答响应")
public record AiChatResponse(
        @Schema(description = "用户问题", example = "为什么事业二部落后？")
        String question,
        @Schema(description = "回答内容", example = "当前为mock回答，真实问数将在AI二期接入模型和数据权限后实现")
        String answer,
        @Schema(description = "原因列表", example = "[\"重点项目达成偏低\"]")
        List<String> reasons,
        @Schema(description = "建议列表", example = "[\"优先核查低达成办事处\"]")
        List<String> suggestions,
        @Schema(description = "数据来源说明", example = "[\"target-service\", \"dashboard-service\"]")
        List<String> dataSources,
        @Schema(description = "模型名称", example = "MOCK_MODEL")
        String modelName,
        @Schema(description = "是否mock结果", example = "true")
        boolean mock
) {
}
