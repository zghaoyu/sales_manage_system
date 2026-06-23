package com.xianjin.spm.message.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.message.dto.FeishuMessageRecordResponse;
import com.xianjin.spm.message.service.MessageService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * MessageController 契约测试，锁定统一响应和 X-User-Id 解析。
 */
class MessageControllerTest {
    private final MessageService service = mock(MessageService.class);
    private final MessageController controller = new MessageController(service);

    @Test
    void messagesShouldParseUserId() {
        when(service.messages(6L)).thenReturn(List.of(message()));

        ApiResponse<List<FeishuMessageRecordResponse>> response = controller.messages("6");

        assertThat(response.data()).hasSize(1);
        verify(service).messages(6L);
    }

    @Test
    void messagesShouldFallbackUserIdToZero() {
        when(service.messages(0L)).thenReturn(List.of());

        ApiResponse<List<FeishuMessageRecordResponse>> response = controller.messages("bad");

        assertThat(response.data()).isEmpty();
        verify(service).messages(0L);
    }

    @Test
    void unreadCountShouldReturnMap() {
        when(service.unreadCount(6L)).thenReturn(2L);

        ApiResponse<Map<String, Long>> response = controller.unreadCount("6");

        assertThat(response.data()).containsEntry("unreadCount", 2L);
        verify(service).unreadCount(6L);
    }

    private FeishuMessageRecordResponse message() {
        return new FeishuMessageRecordResponse(1L, 6L, "标题", "内容", 1, "2026-06-19 03:00:00");
    }
}
