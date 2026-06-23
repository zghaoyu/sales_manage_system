package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "数据权限配置请求")
public record DataScopeConfigRequest(
        @Schema(description = "角色ID，配置角色数据权限时必填") Long roleId,
        @Schema(description = "用户ID，配置个人数据权限时必填") Long userId,
        @Schema(description = "权限范围") String scopeType,
        @Schema(description = "部门ID") Long deptId,
        @Schema(description = "是否包含下级部门") Boolean includeChildren,
        @Schema(description = "指定人员ID") Long targetUserId,
        @Schema(description = "是否启用") Boolean enabled,
        @Schema(description = "备注") String remark
) {
}
