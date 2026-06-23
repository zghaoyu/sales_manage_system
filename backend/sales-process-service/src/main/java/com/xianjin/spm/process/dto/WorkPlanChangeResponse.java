package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "工作计划变更响应")
public record WorkPlanChangeResponse(
        @Schema(description = "变更申请ID") Long id,
        @Schema(description = "计划ID") Long planId,
        @Schema(description = "变更前内容") String beforeContent,
        @Schema(description = "变更后内容") String afterContent,
        @Schema(description = "变更原因") String changeReason,
        @Schema(description = "附件截图地址") String attachmentUrl,
        @Schema(description = "申请人用户ID") Long applyUserId,
        @Schema(description = "审批人用户ID") Long approveUserId,
        @Schema(description = "审批状态") String approveStatus,
        @Schema(description = "审批时间") LocalDateTime approveTime,
        @Schema(description = "驳回原因") String rejectReason
) {}
