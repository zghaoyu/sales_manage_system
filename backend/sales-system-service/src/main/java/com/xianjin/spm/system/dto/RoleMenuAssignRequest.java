package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "角色菜单授权请求")
public record RoleMenuAssignRequest(
        @Schema(description = "角色ID", example = "3")
        Long roleId,
        @Schema(description = "菜单ID列表", example = "[1,2,3]")
        List<Long> menuIds
) {
}
