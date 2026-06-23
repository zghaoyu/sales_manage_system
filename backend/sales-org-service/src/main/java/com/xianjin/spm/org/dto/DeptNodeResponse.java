package com.xianjin.spm.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 部门树节点。
 *
 * @param id 部门 ID
 * @param deptCode 部门编码
 * @param deptName 部门名称
 * @param parentId 上级部门 ID，0 表示根节点
 * @param deptType 组织类型：1 集团，2 事业部，3 办事处，4 小组
 * @param leaderUserId 负责人用户 ID
 * @param sortNo 排序号
 * @param deptStatus 部门状态：0 禁用，1 启用
 * @param feishuDeptId 飞书部门 ID
 * @param hrDeptId HR 部门 ID
 * @param childCount 直接子部门数量
 * @param children 子部门列表
 */
@Schema(description = "部门树节点")
public record DeptNodeResponse(
        @Schema(description = "部门 ID", example = "100")
        Long id,
        @Schema(description = "部门编码", example = "OFFICE_FOSHAN")
        String deptCode,
        @Schema(description = "部门名称", example = "佛山办事处")
        String deptName,
        @Schema(description = "上级部门 ID，0 表示根节点", example = "10")
        Long parentId,
        @Schema(description = "组织类型：1 集团，2 事业部，3 办事处，4 小组", example = "3")
        Integer deptType,
        @Schema(description = "负责人用户 ID", example = "5")
        Long leaderUserId,
        @Schema(description = "排序号", example = "100")
        Integer sortNo,
        @Schema(description = "部门状态：0 禁用，1 启用", example = "1")
        Integer deptStatus,
        @Schema(description = "飞书部门 ID", example = "od_xxx")
        String feishuDeptId,
        @Schema(description = "HR 部门 ID", example = "hr_dept_001")
        String hrDeptId,
        @Schema(description = "直接子部门数量", example = "3")
        Integer childCount,
        @Schema(description = "子部门列表")
        List<DeptNodeResponse> children
) {
}
