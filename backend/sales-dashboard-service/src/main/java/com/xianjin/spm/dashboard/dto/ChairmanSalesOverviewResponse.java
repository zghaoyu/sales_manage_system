package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "董事长销售总览响应")
public record ChairmanSalesOverviewResponse(
        BigDecimal salesAmount,
        BigDecimal targetRate,
        Long divisionCount,
        Long riskCount,
        String updatedAt
) {}
