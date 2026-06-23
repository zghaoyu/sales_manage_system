package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "人员自定义数据权限授权请求")
public record UserDataScopeAssignRequest(
        @Schema(description = "被配置权限的用户ID", example = "6")
        Long userId,
        @Schema(description = "自定义可见部门ID列表", example = "[100,101]")
        List<Long> deptIds,
        @Schema(description = "自定义可见用户ID列表", example = "[6,7]")
        List<Long> userIds
) {
}
