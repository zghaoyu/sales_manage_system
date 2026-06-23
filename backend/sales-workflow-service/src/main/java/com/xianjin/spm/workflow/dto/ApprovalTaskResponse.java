package com.xianjin.spm.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * 审批任务响应。
 *
 * @param id 审批任务 ID
 * @param instanceId 审批实例 ID
 * @param instanceNo 审批实例编号
 * @param title 审批标题
 * @param bizType 业务类型
 * @param bizId 业务 ID
 * @param nodeNo 节点序号
 * @param nodeName 节点名称
 * @param approverUserId 审批人用户 ID
 * @param approverRoleCode 审批角色编码
 * @param approveStatus 审批状态：0 待审，1 通过，2 驳回，3 转交，4 跳过
 * @param approveComment 审批意见
 * @param approveTime 审批时间
 * @param createTime 创建时间
 */
@Schema(description = "审批任务响应")
public record ApprovalTaskResponse(
        @Schema(description = "审批任务 ID", example = "1")
        Long id,
        @Schema(description = "审批实例 ID", example = "1")
        Long instanceId,
        @Schema(description = "审批实例编号", example = "AP202606170001")
        String instanceNo,
        @Schema(description = "审批标题", example = "动力火车 6 月目标调整审批")
        String title,
        @Schema(description = "业务类型", example = "TARGET_ADJUST")
        String bizType,
        @Schema(description = "业务 ID", example = "1001")
        Long bizId,
        @Schema(description = "节点序号", example = "1")
        Integer nodeNo,
        @Schema(description = "节点名称", example = "MVP 单节点审批")
        String nodeName,
        @Schema(description = "审批人用户 ID", example = "5")
        Long approverUserId,
        @Schema(description = "审批角色编码", example = "ROLE_OFFICE_MANAGER")
        String approverRoleCode,
        @Schema(description = "审批状态：0 待审，1 通过，2 驳回，3 转交，4 跳过", example = "0")
        Integer approveStatus,
        @Schema(description = "审批意见", example = "同意调整")
        String approveComment,
        @Schema(description = "审批时间", example = "2026-06-17T10:30:00")
        LocalDateTime approveTime,
        @Schema(description = "创建时间", example = "2026-06-17T10:00:00")
        LocalDateTime createTime
) {
}
