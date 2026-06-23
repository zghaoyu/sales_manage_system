package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 飞书日历配置保存请求。
 *
 * @param calendarCode 日历编码
 * @param calendarName 日历名称
 * @param ownerUserId 负责人用户 ID
 * @param calendarType 日历类型
 * @param remark 备注
 */
@Schema(description = "飞书日历配置保存请求")
public record FeishuCalendarConfigRequest(
        @Schema(description = "日历配置编码", example = "MONTH_MEETING")
        @NotBlank(message = "calendarCode不能为空")
        String calendarCode,

        @Schema(description = "日历名称", example = "月度经营会议日历")
        @NotBlank(message = "calendarName不能为空")
        String calendarName,

        @Schema(description = "日历负责人用户 ID", example = "5")
        Long ownerUserId,

        @Schema(description = "日历类型：1个人，2部门，3项目，4经营会议", example = "4")
        Integer calendarType,

        @Schema(description = "备注", example = "用于自动创建月经营会议")
        String remark) {
}
