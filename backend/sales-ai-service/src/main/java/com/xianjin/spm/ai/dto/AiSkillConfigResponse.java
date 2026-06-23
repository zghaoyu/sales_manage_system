package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI Skill配置响应。
 *
 * @param id Skill配置ID
 * @param skillCode Skill编码
 * @param skillName Skill名称
 * @param skillType Skill类型
 * @param description Skill描述
 * @param handlerClass 处理器类名
 * @param configJson 配置JSON
 * @param skillStatus 状态：0禁用，1启用
 */
@Schema(description = "AI Skill配置响应")
public record AiSkillConfigResponse(
        @Schema(description = "Skill配置ID", example = "1")
        Long id,
        @Schema(description = "Skill编码", example = "DATA_QUERY")
        String skillCode,
        @Schema(description = "Skill名称", example = "数据查询Skill")
        String skillName,
        @Schema(description = "Skill类型", example = "DATA_QUERY")
        String skillType,
        @Schema(description = "Skill描述", example = "查询用户目标、计划、结果和组织架构")
        String description,
        @Schema(description = "处理器类名", example = "com.xianjin.spm.ai.skill.DataQuerySkill")
        String handlerClass,
        @Schema(description = "配置JSON", example = "{\"timeoutSeconds\":30}")
        String configJson,
        @Schema(description = "状态：0禁用，1启用", example = "1")
        Integer skillStatus
) {
}
