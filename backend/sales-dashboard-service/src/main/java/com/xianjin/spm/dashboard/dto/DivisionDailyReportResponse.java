package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "事业部总监日报响应")
public record DivisionDailyReportResponse(
        @Schema(description = "日报ID") Long id,
        @Schema(description = "日报编号") String reportNo,
        @Schema(description = "填报人ID") Long userId,
        @Schema(description = "填报人工号") String employeeNo,
        @Schema(description = "填报人姓名") String username,
        @Schema(description = "填报人角色") String roleName,
        @Schema(description = "办事处ID") Long officeId,
        @Schema(description = "办事处名称") String officeName,
        @Schema(description = "日报日期") LocalDate reportDate,
        @Schema(description = "工作总结") String workSummary,
        @Schema(description = "问题描述") String problemDesc,
        @Schema(description = "需要支持事项") String supportContent,
        @Schema(description = "提交时间") LocalDateTime submitTime,
        @Schema(description = "状态") String reportStatus
) {}
