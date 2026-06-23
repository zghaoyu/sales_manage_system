package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "事业部总监办事处响应")
public record DivisionOfficeResponse(
        @Schema(description = "办事处ID") Long officeId,
        @Schema(description = "办事处名称") String officeName,
        @Schema(description = "负责人用户ID") Long managerUserId,
        @Schema(description = "负责人姓名") String managerName,
        @Schema(description = "销售主任数量") Long salesDirectorCount
) {}
