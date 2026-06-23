package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书日历配置响应。
 *
 * @param id 配置 ID
 * @param calendarCode 日历编码
 * @param calendarName 日历名称
 * @param feishuCalendarId 飞书日历 ID
 * @param calendarType 日历类型
 * @param configStatus 配置状态
 */
@Schema(description = "飞书日历配置响应")
public record FeishuCalendarConfigResponse(
        @Schema(description = "日历配置 ID", example = "1")
        Long id,

        @Schema(description = "日历配置编码", example = "MONTH_MEETING")
        String calendarCode,

        @Schema(description = "日历名称", example = "月度经营会议日历")
        String calendarName,

        @Schema(description = "飞书日历 ID", example = "mock_calendar_id")
        String feishuCalendarId,

        @Schema(description = "日历类型：1个人，2部门，3项目，4经营会议", example = "4")
        Integer calendarType,

        @Schema(description = "状态：0禁用，1启用", example = "1")
        Integer configStatus) {
}
