package com.xianjin.spm.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * 审批任务处理请求。
 *
 * @param taskId 审批任务 ID
 * @param approveStatus 审批处理状态：1 通过，2 驳回
 * @param approveComment 审批意见
 */
@Schema(description = "审批任务处理请求")
public record ApprovalTaskHandleRequest(
        @Schema(description = "审批任务 ID", example = "1")
        @NotNull(message = "taskId must not be null")
        Long taskId,
        @Schema(description = "审批处理状态：1 通过，2 驳回", example = "1")
        @NotNull(message = "approveStatus must not be null")
        Integer approveStatus,
        @Schema(description = "审批意见", example = "同意调整")
        String approveComment
) {
}
