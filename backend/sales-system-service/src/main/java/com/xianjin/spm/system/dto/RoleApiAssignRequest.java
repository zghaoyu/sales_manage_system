package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "角色接口权限授权请求")
public record RoleApiAssignRequest(
        @Schema(description = "角色ID", example = "3")
        Long roleId,
        @Schema(description = "接口权限ID列表", example = "[1,2,3]")
        List<Long> apiIds
) {
}
