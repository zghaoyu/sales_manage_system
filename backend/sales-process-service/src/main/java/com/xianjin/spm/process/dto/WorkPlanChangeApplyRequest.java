package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "工作计划变更申请请求")
public record WorkPlanChangeApplyRequest(
        @Schema(description = "计划ID", requiredMode = Schema.RequiredMode.REQUIRED) Long planId,
        @Schema(description = "变更后计划内容", requiredMode = Schema.RequiredMode.REQUIRED) String afterContent,
        @Schema(description = "变更原因", requiredMode = Schema.RequiredMode.REQUIRED) String changeReason,
        @Schema(description = "附件截图地址", requiredMode = Schema.RequiredMode.REQUIRED) String attachmentUrl
) {}
