package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "销售主任首页响应")
public record SalesDirectorDashboardResponse(
        BigDecimal targetRate,
        BigDecimal score,
        Long todoCount,
        String aiSuggestion
) {}
