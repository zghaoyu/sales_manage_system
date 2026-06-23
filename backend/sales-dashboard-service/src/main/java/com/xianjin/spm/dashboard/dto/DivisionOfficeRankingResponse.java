package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "事业部办事处排行")
public record DivisionOfficeRankingResponse(
        @Schema(description = "办事处ID") Long officeId,
        @Schema(description = "办事处名称") String officeName,
        @Schema(description = "目标数") Long targetCount,
        @Schema(description = "平均达成率") BigDecimal achievementRate,
        @Schema(description = "待审计划数") Long pendingPlanCount,
        @Schema(description = "待审结果数") Long pendingResultCount
) {
}
