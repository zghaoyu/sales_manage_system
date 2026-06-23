package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "事业部总监可见人员响应")
public record DivisionUserResponse(
        @Schema(description = "用户ID") Long userId,
        @Schema(description = "工号") String employeeNo,
        @Schema(description = "姓名") String username,
        @Schema(description = "角色编码") String roleCode,
        @Schema(description = "角色名称") String roleName,
        @Schema(description = "职务") String positionName,
        @Schema(description = "事业部ID") Long divisionId,
        @Schema(description = "事业部名称") String divisionName,
        @Schema(description = "办事处ID") Long officeId,
        @Schema(description = "办事处名称") String officeName,
        @Schema(description = "上级用户ID") Long managerUserId,
        @Schema(description = "上级姓名") String managerName,
        @Schema(description = "在职状态") Integer userStatus
) {}
