package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "营销管理监督看板响应")
public record MarketingDashboardResponse(
        @Schema(description = "目标数量") Long targetCount,
        @Schema(description = "过程记录数量") Long processCount,
        @Schema(description = "待审计划数量") Long pendingPlanCount,
        @Schema(description = "待审结果数量") Long pendingResultCount,
        @Schema(description = "平均目标达成率") BigDecimal avgTargetRate,
        @Schema(description = "数据范围") String dataScope,
        @Schema(description = "事业部ID") Long divisionId,
        @Schema(description = "办事处ID") Long officeId
) {}
