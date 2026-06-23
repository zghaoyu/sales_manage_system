package com.xianjin.spm.dashboard.dto;

import java.math.BigDecimal;

public record MonthlyTargetFeignResponse(
        Long id,
        String periodCode,
        Long divisionId,
        Long officeId,
        Long userId,
        Long indicatorId,
        BigDecimal targetValue,
        BigDecimal actualValue,
        BigDecimal achievementRate,
        Integer auditStatus
) {}
