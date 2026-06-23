package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "工作计划审核请求")
public record WorkPlanApproveRequest(
        @Schema(description = "计划ID", requiredMode = Schema.RequiredMode.REQUIRED) Long planId,
        @Schema(description = "审核结果：1=通过，2=驳回", requiredMode = Schema.RequiredMode.REQUIRED) Integer approveResult,
        @Schema(description = "驳回原因") String rejectReason
) {}
