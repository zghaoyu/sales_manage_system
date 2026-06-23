package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "角色已授权资源ID")
public record RolePermissionIdsResponse(
        @Schema(description = "角色ID", example = "3")
        Long roleId,
        @Schema(description = "已授权资源ID列表", example = "[1,2,3]")
        List<Long> ids
) {
}
