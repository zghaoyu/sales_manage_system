package com.xianjin.spm.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "飞书组织同步结果")
public record FeishuOrgSyncResponse(
        @Schema(description = "新增部门数", example = "1")
        int deptCreated,
        @Schema(description = "更新部门数", example = "2")
        int deptUpdated,
        @Schema(description = "新增用户数", example = "1")
        int userCreated,
        @Schema(description = "更新用户数", example = "2")
        int userUpdated
) {
}
