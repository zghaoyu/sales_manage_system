package com.xianjin.spm.evaluation.dto;

import java.math.BigDecimal;

public record ScoreSubmission(
        Long scoreId,
        Integer scorePeriod,
        String periodCode,
        Long userId,
        String employeeNo,
        Long divisionId,
        Long officeId,
        BigDecimal finalScore,
        boolean created
) {}
