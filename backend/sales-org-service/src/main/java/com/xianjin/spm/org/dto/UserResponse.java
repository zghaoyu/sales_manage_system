package com.xianjin.spm.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 用户详情响应。
 *
 * @param id 用户 ID
 * @param employeeNo 工号，跨系统统一身份键
 * @param username 用户姓名
 * @param mobile 手机号
 * @param email 邮箱
 * @param gender 性别：0 未知，1 男，2 女
 * @param positionName 岗位名称
 * @param jobTitle 职位名称
 * @param deptId 所属部门 ID
 * @param deptName 所属部门名称
 * @param divisionId 所属事业部 ID
 * @param divisionName 所属事业部名称
 * @param officeId 所属办事处 ID
 * @param officeName 所属办事处名称
 * @param managerUserId 直属上级用户 ID
 * @param managerUsername 直属上级姓名
 * @param feishuUserId 飞书 user_id
 * @param feishuOpenId 飞书 open_id
 * @param feishuUnionId 飞书 union_id
 * @param hrUserId HR 用户 ID
 * @param userStatus 用户状态：0 禁用，1 正常，2 离职
 * @param roleCodes 用户角色编码列表
 */
@Schema(description = "用户详情响应")
public record UserResponse(
        @Schema(description = "用户 ID", example = "6")
        Long id,
        @Schema(description = "工号，跨系统统一身份键", example = "SD001")
        String employeeNo,
        @Schema(description = "用户姓名", example = "销售主任张三")
        String username,
        @Schema(description = "手机号", example = "13800000006")
        String mobile,
        @Schema(description = "邮箱", example = "user@example.com")
        String email,
        @Schema(description = "性别：0 未知，1 男，2 女", example = "0")
        Integer gender,
        @Schema(description = "岗位名称", example = "销售主任")
        String positionName,
        @Schema(description = "职位名称", example = "销售主任")
        String jobTitle,
        @Schema(description = "所属部门 ID", example = "100")
        Long deptId,
        @Schema(description = "所属部门名称", example = "佛山办事处")
        String deptName,
        @Schema(description = "所属事业部 ID", example = "10")
        Long divisionId,
        @Schema(description = "所属事业部名称", example = "夜经济事业一部")
        String divisionName,
        @Schema(description = "所属办事处 ID", example = "100")
        Long officeId,
        @Schema(description = "所属办事处名称", example = "佛山办事处")
        String officeName,
        @Schema(description = "直属上级用户 ID", example = "5")
        Long managerUserId,
        @Schema(description = "直属上级姓名", example = "佛山办事处经理")
        String managerUsername,
        @Schema(description = "飞书 user_id", example = "u_xxx")
        String feishuUserId,
        @Schema(description = "飞书 open_id", example = "ou_xxx")
        String feishuOpenId,
        @Schema(description = "飞书 union_id", example = "on_xxx")
        String feishuUnionId,
        @Schema(description = "HR 用户 ID", example = "hr_001")
        String hrUserId,
        @Schema(description = "用户状态：0 禁用，1 正常，2 离职", example = "1")
        Integer userStatus,
        @Schema(description = "用户角色编码列表", example = "[\"ROLE_SALES_DIRECTOR\"]")
        List<String> roleCodes
) {
}
