package com.xianjin.spm.evaluation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "积分汇总响应")
public record PointSummaryResponse(
        @Schema(description = "积分周期", example = "2026-W25") String pointPeriod,
        @Schema(description = "用户 ID", example = "6") Long userId,
        @Schema(description = "员工工号", example = "SD001") String employeeNo,
        @Schema(description = "事业部 ID", example = "10") Long divisionId,
        @Schema(description = "办事处 ID", example = "100") Long officeId,
        @Schema(description = "累计获得积分", example = "172.00") BigDecimal earnedPoints,
        @Schema(description = "累计扣减积分", example = "0.00") BigDecimal deductedPoints,
        @Schema(description = "当前总积分", example = "172.00") BigDecimal totalPoints,
        @Schema(description = "积分明细数量", example = "2") Integer detailCount,
        @Schema(description = "最近积分时间", example = "2026-06-19T10:00:00") LocalDateTime latestPointTime
) {}
