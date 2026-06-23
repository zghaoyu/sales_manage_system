package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "风险预警响应")
public record RiskWarningResponse(
        String riskType,
        String riskLevel,
        String title
) {}
