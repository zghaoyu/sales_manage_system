package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * AI模型配置响应。
 *
 * @param id 模型配置ID
 * @param modelCode 模型编码
 * @param modelName 模型名称
 * @param provider 模型供应商
 * @param apiBaseUrl API基础地址
 * @param apiKeySecretRef API Key密钥引用
 * @param modelVersion 模型版本
 * @param temperature 温度参数
 * @param maxTokens 最大Token数
 * @param modelStatus 状态：0禁用，1启用
 */
@Schema(description = "AI模型配置响应")
public record AiModelConfigResponse(
        @Schema(description = "模型配置ID", example = "1")
        Long id,
        @Schema(description = "模型编码", example = "MOCK_MODEL")
        String modelCode,
        @Schema(description = "模型名称", example = "Mock模型")
        String modelName,
        @Schema(description = "模型供应商", example = "MOCK")
        String provider,
        @Schema(description = "API基础地址", example = "https://api.example.com")
        String apiBaseUrl,
        @Schema(description = "API Key密钥引用，不返回明文", example = "secret://ai/mock")
        String apiKeySecretRef,
        @Schema(description = "模型版本", example = "mock-v1")
        String modelVersion,
        @Schema(description = "温度参数", example = "0.20")
        BigDecimal temperature,
        @Schema(description = "最大Token数", example = "4096")
        Integer maxTokens,
        @Schema(description = "状态：0禁用，1启用", example = "1")
        Integer modelStatus
) {
}
