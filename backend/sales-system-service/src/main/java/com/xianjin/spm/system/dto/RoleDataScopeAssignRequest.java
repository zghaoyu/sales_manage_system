package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "角色数据权限授权请求")
public record RoleDataScopeAssignRequest(
        @Schema(description = "角色ID", example = "3")
        Long roleId,
        @Schema(description = "数据权限：SELF/OFFICE/DIVISION/ALL/CUSTOM 或 1-5", example = "CUSTOM")
        String dataScope,
        @Schema(description = "CUSTOM按部门授权的部门ID列表", example = "[100,101]")
        List<Long> deptIds,
        @Schema(description = "CUSTOM按用户授权的用户ID列表", example = "[6,7]")
        List<Long> userIds
) {
}
