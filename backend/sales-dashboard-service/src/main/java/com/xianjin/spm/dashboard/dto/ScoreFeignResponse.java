package com.xianjin.spm.dashboard.dto;

import java.math.BigDecimal;

public record ScoreFeignResponse(
        Long id,
        Integer scorePeriod,
        String periodCode,
        Long userId,
        BigDecimal totalScore,
        BigDecimal finalScore,
        Integer scoreStatus
) {}
