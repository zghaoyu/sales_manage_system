package com.xianjin.spm.auth.service;

import com.xianjin.spm.auth.config.FeishuAuthProperties;
import com.xianjin.spm.common.BusinessException;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeishuCallbackServiceTest {
    @Test
    void shouldReturnChallengeWhenVerificationTokenMatches() {
        FeishuCallbackService service = new FeishuCallbackService(properties("verify-token", ""));

        Map<String, Object> response = service.handleCallback(Map.of(
                "token", "verify-token",
                "challenge", "challenge-value"));

        assertThat(response).containsEntry("challenge", "challenge-value");
    }

    @Test
    void shouldRejectInvalidVerificationToken() {
        FeishuCallbackService service = new FeishuCallbackService(properties("verify-token", ""));

        assertThatThrownBy(() -> service.handleCallback(Map.of("token", "wrong")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("invalid feishu verification token");
    }

    @Test
    void shouldRejectEncryptedCallbackWithoutPretendingSuccess() {
        FeishuCallbackService service = new FeishuCallbackService(properties("verify-token", "encrypt-key"));

        assertThatThrownBy(() -> service.handleCallback(Map.of("encrypt", "encrypted-payload")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("encrypted feishu callback decrypt is pending real credential integration");
    }

    private FeishuAuthProperties properties(String verificationToken, String encryptKey) {
        return new FeishuAuthProperties(
                "real",
                "app-id",
                "app-secret",
                "https://open.feishu.cn",
                verificationToken,
                encryptKey,
                6600);
    }
}
