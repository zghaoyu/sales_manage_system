package com.xianjin.spm.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * 审批流配置响应。
 *
 * @param id 审批流配置 ID
 * @param flowCode 审批流程编码
 * @param flowName 审批流程名称
 * @param bizType 业务类型
 * @param scopeType 适用范围类型
 * @param scopeId 适用范围 ID
 * @param nodeConfigJson 审批节点配置 JSON
 * @param flowStatus 状态：0 禁用，1 启用
 * @param remark 备注
 * @param updateTime 最后修改时间
 */
@Schema(description = "审批流配置响应")
public record ApprovalFlowConfigResponse(
        @Schema(description = "审批流配置 ID", example = "1")
        Long id,
        @Schema(description = "审批流程编码", example = "TARGET_ADJUST_DEFAULT")
        String flowCode,
        @Schema(description = "审批流程名称", example = "目标调整默认审批流")
        String flowName,
        @Schema(description = "业务类型", example = "TARGET_ADJUST")
        String bizType,
        @Schema(description = "适用范围类型：0 全部，1 事业部，2 办事处，3 岗位", example = "0")
        Integer scopeType,
        @Schema(description = "适用范围 ID，0 表示全部", example = "0")
        Long scopeId,
        @Schema(description = "审批节点配置 JSON", example = "[{\"nodeNo\":1,\"nodeName\":\"直属上级审批\"}]")
        String nodeConfigJson,
        @Schema(description = "状态：0 禁用，1 启用", example = "1")
        Integer flowStatus,
        @Schema(description = "备注", example = "MVP 默认单节点审批")
        String remark,
        @Schema(description = "最后修改时间", example = "2026-06-17T10:00:00")
        LocalDateTime updateTime
) {
}
