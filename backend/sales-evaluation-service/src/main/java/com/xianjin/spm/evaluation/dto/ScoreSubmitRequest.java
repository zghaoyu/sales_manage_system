package com.xianjin.spm.evaluation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "提交评分请求")
public record ScoreSubmitRequest(
        Integer scorePeriod,
        String periodCode,
        Long userId,
        Long evaluatorUserId,
        BigDecimal planScore,
        BigDecimal resultScore,
        BigDecimal targetScore,
        BigDecimal projectScore,
        BigDecimal attitudeScore,
        BigDecimal collaborationScore,
        BigDecimal totalScore,
        BigDecimal managerAdjustScore,
        BigDecimal finalScore,
        String scoreComment
) {}
