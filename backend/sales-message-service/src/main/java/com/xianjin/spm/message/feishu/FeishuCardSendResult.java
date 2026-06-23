package com.xianjin.spm.message.feishu;

public record FeishuCardSendResult(
        boolean success,
        boolean mock,
        String externalId,
        String errorMessage) {
}
