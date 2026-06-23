package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "日报响应")
public record DailyReportResponse(
        @Schema(description = "日报ID") Long id,
        @Schema(description = "日报编号") String reportNo,
        @Schema(description = "填报人用户ID") Long userId,
        @Schema(description = "日报日期") LocalDate reportDate,
        @Schema(description = "工作总结") String summary,
        @Schema(description = "日报状态") String reportStatus
) {}
