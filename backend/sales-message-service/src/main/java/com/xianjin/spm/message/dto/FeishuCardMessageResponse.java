package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书卡片消息发送响应。
 *
 * @param recordId 消息记录 ID
 * @param receiverUserId 接收人用户 ID
 * @param title 卡片标题
 * @param sendStatus 发送状态
 * @param mock 是否 mock 模式
 * @param externalId 飞书消息 ID 占位
 */
@Schema(description = "飞书卡片消息发送响应")
public record FeishuCardMessageResponse(
        @Schema(description = "消息记录 ID", example = "1")
        Long recordId,

        @Schema(description = "接收人用户 ID", example = "6")
        Long receiverUserId,

        @Schema(description = "卡片标题", example = "目标调整审批待处理")
        String title,

        @Schema(description = "发送状态：0待发送，1成功，2失败", example = "1")
        Integer sendStatus,

        @Schema(description = "是否 mock 模式", example = "true")
        boolean mock,

        @Schema(description = "飞书消息 ID 占位", example = "mock-card-message-1")
        String externalId) {
}
