package com.xianjin.spm.message.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.message.dto.FeishuCardMessageRequest;
import com.xianjin.spm.message.dto.FeishuCardMessageResponse;
import com.xianjin.spm.message.dto.FeishuMessageRecordResponse;
import com.xianjin.spm.message.service.FeishuMockService;
import com.xianjin.spm.message.service.MessageService;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * FeishuIntegrationController 消息记录契约测试。
 */
class FeishuIntegrationControllerTest {
    private final FeishuMockService feishuMockService = mock(FeishuMockService.class);
    private final MessageService messageService = mock(MessageService.class);
    private final FeishuIntegrationController controller = new FeishuIntegrationController(feishuMockService, messageService);

    @Test
    void messageRecordsShouldReadFromMessageService() {
        when(messageService.feishuMessageRecords()).thenReturn(List.of(message()));

        ApiResponse<List<FeishuMessageRecordResponse>> response = controller.messageRecords();

        assertThat(response.data()).hasSize(1);
        verify(messageService).feishuMessageRecords();
    }

    @Test
    void sendMessageCardShouldDelegateToMessageService() {
        FeishuCardMessageRequest request = new FeishuCardMessageRequest(
                6L, "APPROVAL_TODO_CARD", "待审批", "请处理审批", "{}");
        when(messageService.sendFeishuCard(request))
                .thenReturn(new FeishuCardMessageResponse(1L, 6L, "待审批", 1, true, "mock-card-message-1"));

        ApiResponse<FeishuCardMessageResponse> response = controller.sendMessageCard(request);

        assertThat(response.data().recordId()).isEqualTo(1L);
        verify(messageService).sendFeishuCard(request);
    }

    private FeishuMessageRecordResponse message() {
        return new FeishuMessageRecordResponse(1L, 6L, "标题", "内容", 1, "2026-06-19 03:00:00");
    }
}
