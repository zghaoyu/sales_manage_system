package com.xianjin.spm.message.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.message.dto.FeishuCardMessageRequest;
import com.xianjin.spm.message.dto.FeishuCardMessageResponse;
import com.xianjin.spm.message.dto.FeishuMessageRecordResponse;
import com.xianjin.spm.message.feishu.FeishuCardSendResult;
import com.xianjin.spm.message.feishu.FeishuMessageAdapter;
import com.xianjin.spm.message.repository.MessageRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * MessageService 单元测试，锁定用户上下文和 Repository 委托。
 */
class MessageServiceTest {
    private final MessageRepository repository = mock(MessageRepository.class);
    private final FeishuMessageAdapter adapter = mock(FeishuMessageAdapter.class);
    private final MessageService service = new MessageService(repository, adapter);

    @Test
    void messagesShouldRequireUserContext() {
        assertThatThrownBy(() -> service.messages(0L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("missing user context");
    }

    @Test
    void messagesShouldDelegateToRepository() {
        when(repository.findMessages(6L)).thenReturn(List.of(message()));

        assertThat(service.messages(6L)).hasSize(1);
        verify(repository).findMessages(6L);
    }

    @Test
    void unreadCountShouldDelegateToRepository() {
        when(repository.countUnread(6L)).thenReturn(3L);

        assertThat(service.unreadCount(6L)).isEqualTo(3L);
        verify(repository).countUnread(6L);
    }

    @Test
    void feishuMessageRecordsShouldDelegateToRepository() {
        when(repository.findFeishuMessageRecords()).thenReturn(List.of(message()));

        assertThat(service.feishuMessageRecords()).hasSize(1);
        verify(repository).findFeishuMessageRecords();
    }

    @Test
    void sendFeishuCardShouldRequireReceiverUser() {
        FeishuCardMessageRequest request = new FeishuCardMessageRequest(
                0L, "APPROVAL_TODO_CARD", "待审批", "请处理审批", "{}");

        assertThatThrownBy(() -> service.sendFeishuCard(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("missing user context");
    }

    @Test
    void sendFeishuCardShouldDelegateToRepository() {
        FeishuCardMessageRequest request = new FeishuCardMessageRequest(
                6L, "APPROVAL_TODO_CARD", "待审批", "请处理审批", "{}");
        when(adapter.sendCard(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new FeishuCardSendResult(true, true, "mock-card-message-1", null));
        when(repository.createFeishuCardMessage(org.mockito.ArgumentMatchers.eq(request), org.mockito.ArgumentMatchers.any()))
                .thenReturn(new FeishuCardMessageResponse(1L, 6L, "待审批", 1, true, "mock-card-message-1"));

        assertThat(service.sendFeishuCard(request).recordId()).isEqualTo(1L);
        verify(adapter).sendCard(org.mockito.ArgumentMatchers.any());
        verify(repository).createFeishuCardMessage(org.mockito.ArgumentMatchers.eq(request), org.mockito.ArgumentMatchers.any());
    }

    private FeishuMessageRecordResponse message() {
        return new FeishuMessageRecordResponse(1L, 6L, "标题", "内容", 1, "2026-06-19 03:00:00");
    }
}
