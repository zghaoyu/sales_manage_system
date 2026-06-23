package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "人员角色授权请求")
public record UserRoleAssignRequest(
        @Schema(description = "用户 ID", example = "6")
        Long userId,
        @Schema(description = "角色 ID 列表", example = "[6]")
        List<Long> roleIds
) {
}
