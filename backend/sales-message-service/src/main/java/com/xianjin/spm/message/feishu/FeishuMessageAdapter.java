package com.xianjin.spm.message.feishu;

public interface FeishuMessageAdapter {
    FeishuCardSendResult sendCard(FeishuCardSendCommand command);
}
