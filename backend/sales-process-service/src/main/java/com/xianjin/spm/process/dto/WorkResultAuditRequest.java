package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "工作结果审核请求")
public record WorkResultAuditRequest(
        @Schema(description = "结果ID", requiredMode = Schema.RequiredMode.REQUIRED) Long resultId,
        @Schema(description = "审核结果：1=通过，2=驳回，3=异常", requiredMode = Schema.RequiredMode.REQUIRED) Integer auditResult,
        @Schema(description = "审核备注/驳回原因") String auditRemark
) {}
