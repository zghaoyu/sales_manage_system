package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 飞书日程保存请求。
 *
 * @param eventType 日程类型
 * @param eventTitle 日程标题
 * @param eventDescription 日程描述
 * @param startTime 开始时间
 * @param endTime 结束时间
 * @param organizerUserId 组织者用户 ID
 * @param attendeeUserIds 参会人用户 ID，逗号分隔
 */
@Schema(description = "飞书日程保存请求")
public record FeishuCalendarEventRequest(
        @Schema(description = "日程类型：WEEK_REVIEW、MONTH_MEETING、PROJECT_MEETING、RISK_MEETING、CUSTOM", example = "MONTH_MEETING")
        @NotBlank(message = "eventType不能为空")
        String eventType,

        @Schema(description = "日程标题", example = "6月夜经济事业部经营会议")
        @NotBlank(message = "eventTitle不能为空")
        String eventTitle,

        @Schema(description = "日程描述", example = "复盘月度目标达成和重点项目风险")
        String eventDescription,

        @Schema(description = "开始时间", example = "2026-06-30 10:00:00")
        @NotBlank(message = "startTime不能为空")
        String startTime,

        @Schema(description = "结束时间", example = "2026-06-30 11:30:00")
        @NotBlank(message = "endTime不能为空")
        String endTime,

        @Schema(description = "组织者用户 ID", example = "5")
        Long organizerUserId,

        @Schema(description = "参会人用户 ID，逗号分隔", example = "3,4,5,6")
        String attendeeUserIds) {
}
