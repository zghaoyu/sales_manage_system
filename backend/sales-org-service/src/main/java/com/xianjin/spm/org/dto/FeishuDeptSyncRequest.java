package com.xianjin.spm.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "飞书部门同步项")
public record FeishuDeptSyncRequest(
        @Schema(description = "飞书部门 ID", example = "od-foshan")
        String feishuDeptId,
        @Schema(description = "部门编码", example = "OFFICE_FOSHAN")
        String deptCode,
        @Schema(description = "部门名称", example = "佛山办事处")
        String deptName,
        @Schema(description = "上级飞书部门 ID", example = "od-division")
        String parentFeishuDeptId,
        @Schema(description = "上级部门 ID", example = "10")
        Long parentId,
        @Schema(description = "组织类型：1集团，2事业部，3办事处，4小组", example = "3")
        Integer deptType,
        @Schema(description = "负责人用户 ID", example = "5")
        Long leaderUserId,
        @Schema(description = "排序号", example = "100")
        Integer sortNo,
        @Schema(description = "部门状态：0禁用，1启用", example = "1")
        Integer deptStatus
) {
}
