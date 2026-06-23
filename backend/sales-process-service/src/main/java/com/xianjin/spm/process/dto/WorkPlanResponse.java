package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "工作计划响应")
public record WorkPlanResponse(
        @Schema(description = "计划ID") Long id,
        @Schema(description = "计划编号") String planNo,
        @Schema(description = "填报人用户ID") Long userId,
        @Schema(description = "填报人工号") String employeeNo,
        @Schema(description = "事业部ID") Long divisionId,
        @Schema(description = "办事处ID") Long officeId,
        @Schema(description = "计划日期") LocalDate planDate,
        @Schema(description = "工作类型") String workType,
        @Schema(description = "计划内容") String planContent,
        @Schema(description = "计划状态") String planStatus,
        @Schema(description = "提交时间") LocalDateTime submitTime,
        @Schema(description = "审核人用户ID") Long approveUserId,
        @Schema(description = "审核时间") LocalDateTime approveTime,
        @Schema(description = "驳回原因") String rejectReason
) {
    public WorkPlanResponse(Long id, String planNo, Long userId, String employeeNo, Long officeId,
                            LocalDate planDate, String planContent, String planStatus) {
        this(id, planNo, userId, employeeNo, null, officeId, planDate, null, planContent, planStatus,
                null, null, null, null);
    }
}
