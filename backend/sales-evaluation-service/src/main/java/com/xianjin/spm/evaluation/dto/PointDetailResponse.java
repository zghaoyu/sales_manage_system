package com.xianjin.spm.evaluation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "积分明细响应")
public record PointDetailResponse(
        @Schema(description = "积分明细 ID", example = "1") Long id,
        @Schema(description = "积分流水号", example = "PT-SCORE-20") String pointNo,
        @Schema(description = "用户 ID", example = "6") Long userId,
        @Schema(description = "员工工号", example = "SD001") String employeeNo,
        @Schema(description = "事业部 ID", example = "10") Long divisionId,
        @Schema(description = "办事处 ID", example = "100") Long officeId,
        @Schema(description = "积分周期", example = "2026-W25") String pointPeriod,
        @Schema(description = "积分日期", example = "2026-06-19") LocalDate pointDate,
        @Schema(description = "积分类型", example = "SCORE") String pointType,
        @Schema(description = "积分方向：1=增加，2=扣减", example = "1") Integer pointDirection,
        @Schema(description = "积分值", example = "86.00") BigDecimal pointValue,
        @Schema(description = "业务类型", example = "WORK_SCORE") String bizType,
        @Schema(description = "业务 ID", example = "20") Long bizId,
        @Schema(description = "来源评分 ID", example = "20") Long sourceScoreId,
        @Schema(description = "积分原因", example = "评分积分") String reason,
        @Schema(description = "说明", example = "评分积分") String remark
) {}
