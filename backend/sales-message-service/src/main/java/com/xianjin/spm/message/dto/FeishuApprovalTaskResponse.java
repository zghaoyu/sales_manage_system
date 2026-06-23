package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书审批任务响应。
 *
 * @param id 任务 ID
 * @param instanceId 审批实例 ID
 * @param taskNo 任务编号
 * @param approverUserId 审批人用户 ID
 * @param feishuTaskId 飞书任务 ID
 * @param taskStatus 任务状态
 */
@Schema(description = "飞书审批任务响应")
public record FeishuApprovalTaskResponse(
        @Schema(description = "审批任务 ID", example = "1")
        Long id,

        @Schema(description = "审批实例 ID", example = "1")
        Long instanceId,

        @Schema(description = "审批任务编号", example = "FAT202606170001")
        String taskNo,

        @Schema(description = "审批人用户 ID", example = "5")
        Long approverUserId,

        @Schema(description = "飞书审批任务 ID", example = "mock_task_id")
        String feishuTaskId,

        @Schema(description = "任务状态：0待处理，1通过，2驳回", example = "0")
        Integer taskStatus) {
}
