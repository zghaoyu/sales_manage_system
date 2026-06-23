package com.xianjin.spm.message.feishu;

import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "feishu", name = "mode", havingValue = "mock", matchIfMissing = true)
public class MockFeishuMessageAdapter implements FeishuMessageAdapter {
    @Override
    public FeishuCardSendResult sendCard(FeishuCardSendCommand command) {
        return new FeishuCardSendResult(true, true, "mock-feishu-message-" + UUID.randomUUID(), null);
    }
}
