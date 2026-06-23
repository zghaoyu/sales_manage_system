package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "事业部总监周报响应")
public record DivisionWeeklyReportResponse(
        @Schema(description = "周报ID") Long id,
        @Schema(description = "周报编号") String reportNo,
        @Schema(description = "周期编码") String periodCode,
        @Schema(description = "填报人ID") Long userId,
        @Schema(description = "填报人姓名") String username,
        @Schema(description = "填报人角色") String roleName,
        @Schema(description = "办事处ID") Long officeId,
        @Schema(description = "办事处名称") String officeName,
        @Schema(description = "周开始日期") LocalDate weekStartDate,
        @Schema(description = "周结束日期") LocalDate weekEndDate,
        @Schema(description = "目标达成总结") String targetSummary,
        @Schema(description = "本周工作总结") String workSummary,
        @Schema(description = "本周成果总结") String achievementSummary,
        @Schema(description = "问题与困难") String problemSummary,
        @Schema(description = "下周计划") String nextWeekPlan,
        @Schema(description = "提交时间") LocalDateTime submitTime,
        @Schema(description = "状态") String reportStatus,
        @Schema(description = "上级评分或点评") String managerComment
) {}
