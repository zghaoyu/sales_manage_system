package com.xianjin.spm.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "飞书用户同步项")
public record FeishuUserSyncRequest(
        @Schema(description = "员工号", example = "SD001")
        String employeeNo,
        @Schema(description = "用户姓名", example = "销售主任张三")
        String username,
        @Schema(description = "手机号", example = "13800000006")
        String mobile,
        @Schema(description = "邮箱", example = "user@example.com")
        String email,
        @Schema(description = "性别：0未知，1男，2女", example = "0")
        Integer gender,
        @Schema(description = "岗位名称", example = "销售主任")
        String positionName,
        @Schema(description = "职位名称", example = "销售主任")
        String jobTitle,
        @Schema(description = "飞书 user_id", example = "ou_xxx")
        String feishuUserId,
        @Schema(description = "飞书 open_id", example = "ou_open_xxx")
        String feishuOpenId,
        @Schema(description = "飞书 union_id", example = "on_union_xxx")
        String feishuUnionId,
        @Schema(description = "所属飞书部门 ID", example = "od-foshan")
        String feishuDeptId,
        @Schema(description = "所属部门 ID", example = "100")
        Long deptId,
        @Schema(description = "直属上级员工号", example = "OM001")
        String managerEmployeeNo,
        @Schema(description = "用户状态：0禁用，1正常，2离职", example = "1")
        Integer userStatus
) {
}
