package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书审批定义响应。
 *
 * @param id 审批定义 ID
 * @param definitionCode 本系统审批定义编码
 * @param definitionName 审批定义名称
 * @param bizType 业务类型
 * @param feishuApprovalCode 飞书审批定义 Code
 * @param definitionStatus 状态
 */
@Schema(description = "飞书审批定义响应")
public record FeishuApprovalDefinitionResponse(
        @Schema(description = "审批定义 ID", example = "1")
        Long id,

        @Schema(description = "本系统审批定义编码", example = "TARGET_ADJUST")
        String definitionCode,

        @Schema(description = "审批定义名称", example = "目标调整审批")
        String definitionName,

        @Schema(description = "业务类型", example = "TARGET_ADJUST")
        String bizType,

        @Schema(description = "飞书审批定义 Code", example = "mock_approval_code")
        String feishuApprovalCode,

        @Schema(description = "状态：0禁用，1启用", example = "1")
        Integer definitionStatus) {
}
