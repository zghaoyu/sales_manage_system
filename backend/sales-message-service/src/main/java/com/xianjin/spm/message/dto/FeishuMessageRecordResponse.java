package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书消息发送记录响应。
 *
 * @param id 记录 ID
 * @param receiverUserId 接收人用户 ID
 * @param title 消息标题
 * @param content 消息内容
 * @param sendStatus 发送状态
 * @param createTime 创建时间
 */
@Schema(description = "飞书消息发送记录响应")
public record FeishuMessageRecordResponse(
        @Schema(description = "消息记录 ID", example = "1")
        Long id,

        @Schema(description = "接收人用户 ID", example = "6")
        Long receiverUserId,

        @Schema(description = "消息标题", example = "今日待办提醒")
        String title,

        @Schema(description = "消息内容", example = "待审核计划：5，待评价日报：12")
        String content,

        @Schema(description = "发送状态：0待发送，1成功，2失败", example = "1")
        Integer sendStatus,

        @Schema(description = "创建时间", example = "2026-06-17 18:00:00")
        String createTime) {
}
