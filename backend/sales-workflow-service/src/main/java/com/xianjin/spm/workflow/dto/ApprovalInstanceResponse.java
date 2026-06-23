package com.xianjin.spm.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批实例详情响应。
 *
 * @param id 审批实例 ID
 * @param instanceNo 审批实例编号
 * @param flowCode 审批流程编码
 * @param bizType 业务类型
 * @param bizId 业务 ID
 * @param title 审批标题
 * @param applyUserId 申请人用户 ID
 * @param currentNodeNo 当前节点序号
 * @param approveStatus 审批状态：0 审批中，1 通过，2 驳回，3 撤回，4 取消
 * @param startTime 发起时间
 * @param endTime 结束时间
 * @param remark 备注
 * @param tasks 审批任务列表
 */
@Schema(description = "审批实例详情响应")
public record ApprovalInstanceResponse(
        @Schema(description = "审批实例 ID", example = "1")
        Long id,
        @Schema(description = "审批实例编号", example = "AP202606170001")
        String instanceNo,
        @Schema(description = "审批流程编码", example = "TARGET_ADJUST_DEFAULT")
        String flowCode,
        @Schema(description = "业务类型", example = "TARGET_ADJUST")
        String bizType,
        @Schema(description = "业务 ID", example = "1001")
        Long bizId,
        @Schema(description = "审批标题", example = "动力火车 6 月目标调整审批")
        String title,
        @Schema(description = "申请人用户 ID", example = "6")
        Long applyUserId,
        @Schema(description = "当前节点序号", example = "1")
        Integer currentNodeNo,
        @Schema(description = "审批状态：0 审批中，1 通过，2 驳回，3 撤回，4 取消", example = "0")
        Integer approveStatus,
        @Schema(description = "发起时间", example = "2026-06-17T10:00:00")
        LocalDateTime startTime,
        @Schema(description = "结束时间", example = "2026-06-17T10:30:00")
        LocalDateTime endTime,
        @Schema(description = "备注", example = "目标值从 100 调整为 120")
        String remark,
        @Schema(description = "审批任务列表")
        List<ApprovalTaskResponse> tasks
) {
}
