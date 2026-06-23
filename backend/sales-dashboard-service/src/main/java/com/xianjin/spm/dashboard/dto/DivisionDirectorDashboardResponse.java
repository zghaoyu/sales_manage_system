package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "事业部总监总览")
public record DivisionDirectorDashboardResponse(
        @Schema(description = "事业部ID") Long divisionId,
        @Schema(description = "月度目标数") Long targetCount,
        @Schema(description = "过程记录数") Long processCount,
        @Schema(description = "待审计划数") Long pendingPlanCount,
        @Schema(description = "待审结果数") Long pendingResultCount,
        @Schema(description = "平均目标达成率") BigDecimal avgTargetRate
) {
}
