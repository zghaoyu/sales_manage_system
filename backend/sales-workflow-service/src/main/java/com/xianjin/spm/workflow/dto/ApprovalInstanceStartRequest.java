package com.xianjin.spm.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 发起审批实例请求。
 *
 * @param flowCode 审批流程编码
 * @param bizType 业务类型
 * @param bizId 业务 ID
 * @param title 审批标题
 * @param approverUserId MVP 单节点审批人用户 ID
 * @param approverRoleCode MVP 单节点审批角色编码
 * @param remark 备注
 */
@Schema(description = "发起审批实例请求")
public record ApprovalInstanceStartRequest(
        @Schema(description = "审批流程编码", example = "TARGET_ADJUST_DEFAULT")
        @NotBlank(message = "flowCode must not be blank")
        String flowCode,
        @Schema(description = "业务类型", example = "TARGET_ADJUST")
        @NotBlank(message = "bizType must not be blank")
        String bizType,
        @Schema(description = "业务 ID", example = "1001")
        @NotNull(message = "bizId must not be null")
        Long bizId,
        @Schema(description = "审批标题", example = "动力火车 6 月目标调整审批")
        @NotBlank(message = "title must not be blank")
        String title,
        @Schema(description = "MVP 单节点审批人用户 ID", example = "5")
        Long approverUserId,
        @Schema(description = "MVP 单节点审批角色编码", example = "ROLE_OFFICE_MANAGER")
        String approverRoleCode,
        @Schema(description = "备注", example = "目标值从 100 调整为 120")
        String remark
) {
}
