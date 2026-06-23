package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "数据权限配置")
public record DataScopeConfigResponse(
        Long id,
        Long roleId,
        Long userId,
        String scopeType,
        Long deptId,
        String deptName,
        Boolean includeChildren,
        Long targetUserId,
        String targetUsername,
        Boolean enabled,
        String remark
) {
}
