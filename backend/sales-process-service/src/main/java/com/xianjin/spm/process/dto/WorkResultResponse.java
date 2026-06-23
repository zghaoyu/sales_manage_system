package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "工作结果响应")
public record WorkResultResponse(
        @Schema(description = "结果ID") Long id,
        @Schema(description = "结果编号") String resultNo,
        @Schema(description = "关联计划ID") Long planId,
        @Schema(description = "填报人用户ID") Long userId,
        @Schema(description = "填报人工号") String employeeNo,
        @Schema(description = "事业部ID") Long divisionId,
        @Schema(description = "办事处ID") Long officeId,
        @Schema(description = "结果日期") LocalDate resultDate,
        @Schema(description = "实际工作内容") String resultContent,
        @Schema(description = "完成状态") Integer completionStatus,
        @Schema(description = "审核状态") String auditStatus,
        @Schema(description = "审核人用户ID") Long auditUserId,
        @Schema(description = "审核时间") LocalDateTime auditTime,
        @Schema(description = "审核备注/驳回原因") String auditRemark
) {
    public WorkResultResponse(Long id, String resultNo, Long planId, Long userId,
                              LocalDate resultDate, String resultContent, String auditStatus) {
        this(id, resultNo, planId, userId, null, null, null, resultDate, resultContent, null,
                auditStatus, null, null, null);
    }
}
