package com.xianjin.spm.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * 审批流配置启停请求。
 *
 * @param id 审批流配置 ID
 * @param flowStatus 状态：0 禁用，1 启用
 */
@Schema(description = "审批流配置启停请求")
public record ApprovalFlowStatusRequest(
        @Schema(description = "审批流配置 ID", example = "1")
        @NotNull(message = "id must not be null")
        Long id,
        @Schema(description = "状态：0 禁用，1 启用", example = "1")
        @NotNull(message = "flowStatus must not be null")
        Integer flowStatus
) {
}
