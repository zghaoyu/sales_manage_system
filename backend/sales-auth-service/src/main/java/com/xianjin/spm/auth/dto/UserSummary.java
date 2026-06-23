package com.xianjin.spm.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录态中的用户摘要。
 *
 * @param id 用户 ID
 * @param employeeNo 工号，跨 HR、飞书、分销和本系统的统一身份键
 * @param username 用户姓名
 * @param mobile 手机号
 * @param deptId 当前所属部门 ID
 * @param divisionId 所属事业部 ID
 * @param officeId 所属办事处 ID
 */
@Schema(description = "登录态用户摘要")
public record UserSummary(
        @Schema(description = "用户 ID", example = "6")
        Long id,
        @Schema(description = "工号，跨系统统一身份键", example = "SD001")
        String employeeNo,
        @Schema(description = "用户姓名", example = "销售主任张三")
        String username,
        @Schema(description = "手机号", example = "13800000006")
        String mobile,
        @Schema(description = "当前所属部门 ID", example = "100")
        Long deptId,
        @Schema(description = "所属事业部 ID", example = "10")
        Long divisionId,
        @Schema(description = "所属办事处 ID", example = "100")
        Long officeId
) {
}
