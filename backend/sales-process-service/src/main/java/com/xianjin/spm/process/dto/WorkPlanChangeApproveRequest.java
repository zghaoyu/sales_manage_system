package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "工作计划变更审批请求")
public record WorkPlanChangeApproveRequest(
        @Schema(description = "变更申请ID", requiredMode = Schema.RequiredMode.REQUIRED) Long changeId,
        @Schema(description = "审批结果：1=通过，2=驳回", requiredMode = Schema.RequiredMode.REQUIRED) Integer approveResult,
        @Schema(description = "驳回原因") String rejectReason
) {}
