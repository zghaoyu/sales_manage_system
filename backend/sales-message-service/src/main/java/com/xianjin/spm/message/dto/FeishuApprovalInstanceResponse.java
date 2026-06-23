package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书审批实例响应。
 *
 * @param id 审批实例 ID
 * @param instanceNo 本系统审批实例编号
 * @param bizType 业务类型
 * @param approvalTitle 审批标题
 * @param feishuInstanceCode 飞书审批实例 Code
 * @param approvalStatus 审批状态
 * @param submitTime 提交时间
 */
@Schema(description = "飞书审批实例响应")
public record FeishuApprovalInstanceResponse(
        @Schema(description = "审批实例 ID", example = "1")
        Long id,

        @Schema(description = "本系统审批实例编号", example = "FAI202606170001")
        String instanceNo,

        @Schema(description = "业务类型", example = "TARGET_ADJUST")
        String bizType,

        @Schema(description = "审批标题", example = "6月动力火车目标调整")
        String approvalTitle,

        @Schema(description = "飞书审批实例 Code", example = "mock_instance_code")
        String feishuInstanceCode,

        @Schema(description = "审批状态：0草稿，1审批中，2通过，3驳回，4撤回，5作废", example = "1")
        Integer approvalStatus,

        @Schema(description = "提交时间", example = "2026-06-17 10:00:00")
        String submitTime) {
}
