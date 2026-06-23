package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "系统组织人员")
public record SystemOrgUserResponse(
        Long id,
        String employeeNo,
        String username,
        String mobile,
        String email,
        String positionName,
        String jobTitle,
        Long deptId,
        String deptName,
        Long divisionId,
        String divisionName,
        Long officeId,
        String officeName,
        Long managerUserId,
        String managerUsername,
        Integer userStatus,
        List<String> roleCodes
) {
}
