package com.xianjin.spm.message.feishu;

public record FeishuCardSendCommand(
        Long receiverUserId,
        String title,
        String content,
        String cardJson) {
}
