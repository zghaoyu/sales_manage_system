package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书日程响应。
 *
 * @param id 日程 ID
 * @param eventNo 本系统日程编号
 * @param eventType 日程类型
 * @param eventTitle 日程标题
 * @param feishuEventId 飞书日程 ID
 * @param startTime 开始时间
 * @param endTime 结束时间
 * @param eventStatus 状态
 */
@Schema(description = "飞书日程响应")
public record FeishuCalendarEventResponse(
        @Schema(description = "日程 ID", example = "1")
        Long id,

        @Schema(description = "本系统日程编号", example = "FCE202606170001")
        String eventNo,

        @Schema(description = "日程类型", example = "MONTH_MEETING")
        String eventType,

        @Schema(description = "日程标题", example = "6月夜经济事业部经营会议")
        String eventTitle,

        @Schema(description = "飞书日程 ID", example = "mock_event_id")
        String feishuEventId,

        @Schema(description = "开始时间", example = "2026-06-30 10:00:00")
        String startTime,

        @Schema(description = "结束时间", example = "2026-06-30 11:30:00")
        String endTime,

        @Schema(description = "状态：0取消，1有效，2已完成", example = "1")
        Integer eventStatus) {
}
