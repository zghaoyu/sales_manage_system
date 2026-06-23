package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "周报保存请求")
public record WeeklyReportSaveRequest(
        @Schema(description = "周报ID") Long id,
        @Schema(description = "周报编号", requiredMode = Schema.RequiredMode.REQUIRED) String reportNo,
        @Schema(description = "周期编码", requiredMode = Schema.RequiredMode.REQUIRED) String periodCode,
        @Schema(description = "填报人用户ID", requiredMode = Schema.RequiredMode.REQUIRED) Long userId,
        @Schema(description = "事业部ID") Long divisionId,
        @Schema(description = "办事处ID") Long officeId,
        @Schema(description = "周开始日期", requiredMode = Schema.RequiredMode.REQUIRED) LocalDate weekStartDate,
        @Schema(description = "周结束日期", requiredMode = Schema.RequiredMode.REQUIRED) LocalDate weekEndDate,
        @Schema(description = "目标达成总结", requiredMode = Schema.RequiredMode.REQUIRED) String targetSummary,
        @Schema(description = "本周工作总结", requiredMode = Schema.RequiredMode.REQUIRED) String workSummary,
        @Schema(description = "本周成果总结") String achievementSummary,
        @Schema(description = "问题与困难") String problemSummary,
        @Schema(description = "下周计划") String nextWeekPlan,
        @Schema(description = "周报状态：0=草稿，1=已提交") Integer reportStatus
) {}
