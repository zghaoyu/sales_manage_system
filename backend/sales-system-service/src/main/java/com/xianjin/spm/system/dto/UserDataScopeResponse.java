package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "人员自定义数据权限响应")
public record UserDataScopeResponse(
        @Schema(description = "用户ID", example = "6")
        Long userId,
        @Schema(description = "已配置的可见部门ID列表", example = "[100,101]")
        List<Long> deptIds,
        @Schema(description = "已配置的可见用户ID列表", example = "[6,7]")
        List<Long> userIds,
        @Schema(description = "按直属上级关系默认可见的下级用户ID列表", example = "[8,9]")
        List<Long> subordinateUserIds
) {
}
