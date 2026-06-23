package com.xianjin.spm.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书审批回调请求。
 *
 * @param eventId 飞书事件 ID
 * @param eventType 飞书事件类型
 * @param instanceId 本系统审批实例 ID
 * @param taskId 本系统审批任务 ID
 * @param approveStatus 审批状态：1 通过，2 驳回
 * @param action 飞书动作：APPROVE 或 REJECT
 * @param approveComment 审批意见
 * @param operatorUserId 操作人用户 ID
 */
@Schema(description = "飞书审批回调请求")
public record FeishuApprovalCallbackRequest(
        @Schema(description = "飞书事件 ID", example = "evt_mock_001")
        String eventId,

        @Schema(description = "飞书事件类型", example = "approval_instance")
        String eventType,

        @Schema(description = "本系统审批实例 ID", example = "1")
        Long instanceId,

        @Schema(description = "本系统审批任务 ID", example = "1")
        Long taskId,

        @Schema(description = "审批状态：1通过，2驳回", example = "1")
        Integer approveStatus,

        @Schema(description = "飞书动作：APPROVE 或 REJECT", example = "APPROVE")
        String action,

        @Schema(description = "审批意见", example = "飞书回调同意")
        String approveComment,

        @Schema(description = "操作人用户 ID", example = "5")
        Long operatorUserId) {
}
