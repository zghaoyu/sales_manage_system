package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "团队成员响应")
public record TeamMemberResponse(
        Long userId,
        String employeeNo,
        String username,
        String roleName,
        BigDecimal score
) {}
