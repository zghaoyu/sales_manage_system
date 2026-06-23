package com.xianjin.spm.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "飞书开放平台通讯录同步结果")
public record FeishuOpenApiSyncResponse(
        @Schema(description = "同步模式", example = "real")
        String mode,
        @Schema(description = "从飞书拉取到的部门数", example = "12")
        int departmentsFetched,
        @Schema(description = "从飞书拉取到的用户数", example = "120")
        int usersFetched,
        @Schema(description = "因缺少 employee_no 等原因跳过的用户数", example = "3")
        int skippedUsers,
        @Schema(description = "失败原因列表")
        List<String> failureReasons,
        @Schema(description = "新增部门数", example = "1")
        int deptCreated,
        @Schema(description = "更新部门数", example = "2")
        int deptUpdated,
        @Schema(description = "新增用户数", example = "5")
        int userCreated,
        @Schema(description = "更新用户数", example = "20")
        int userUpdated
) {
}
