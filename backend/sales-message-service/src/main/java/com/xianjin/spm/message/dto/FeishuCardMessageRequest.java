package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 飞书卡片消息发送请求。
 *
 * @param receiverUserId 接收人用户 ID
 * @param templateCode 消息模板编码
 * @param title 卡片标题
 * @param content 卡片摘要内容
 * @param cardJson 飞书卡片 JSON，mock 阶段原样落消息记录
 */
@Schema(description = "飞书卡片消息发送请求")
public record FeishuCardMessageRequest(
        @Schema(description = "接收人用户 ID", example = "6")
        @NotNull(message = "receiverUserId must not be null")
        Long receiverUserId,

        @Schema(description = "消息模板编码", example = "APPROVAL_TODO_CARD")
        String templateCode,

        @Schema(description = "卡片标题", example = "目标调整审批待处理")
        @NotBlank(message = "title must not be blank")
        String title,

        @Schema(description = "卡片摘要内容", example = "动力火车 6 月目标调整等待审批")
        @NotBlank(message = "content must not be blank")
        String content,

        @Schema(description = "飞书卡片 JSON", example = "{\"config\":{\"wide_screen_mode\":true}}")
        String cardJson) {
}
