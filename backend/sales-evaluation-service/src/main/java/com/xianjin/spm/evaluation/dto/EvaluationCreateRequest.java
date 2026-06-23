package com.xianjin.spm.evaluation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "创建评价请求")
public record EvaluationCreateRequest(
        Long resultId,
        Long planId,
        Long evaluatedUserId,
        Long evaluatorUserId,
        LocalDate evaluationDate,
        String advantage,
        String problem,
        String suggestion,
        String tomorrowRequirement,
        String evaluationContent,
        Integer aiGenerated
) {}
