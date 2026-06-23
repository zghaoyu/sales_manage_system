package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "事业部总监数据范围响应")
public record DivisionDataScopeResponse(
        @Schema(description = "当前用户ID") Long userId,
        @Schema(description = "数据范围") String dataScope,
        @Schema(description = "事业部ID") Long divisionId,
        @Schema(description = "办事处ID") Long officeId,
        @Schema(description = "自定义用户ID") List<Long> customUserIds,
        @Schema(description = "可查看日报") Boolean dailyReportVisible,
        @Schema(description = "可查看周报") Boolean weeklyReportVisible,
        @Schema(description = "可查看目标") Boolean targetVisible,
        @Schema(description = "可审批目标调整") Boolean targetAdjustmentApprovable
) {}
