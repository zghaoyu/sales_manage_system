package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "办事处经理首页响应")
public record OfficeManagerDashboardResponse(
        String officeName,
        Long teamMemberCount,
        Long pendingPlanCount,
        Long pendingResultCount,
        BigDecimal targetRate
) {}
